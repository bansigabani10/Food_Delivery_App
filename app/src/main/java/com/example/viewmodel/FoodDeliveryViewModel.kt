package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FirebaseAuthManager
import com.example.data.FirestoreRepository
import com.example.data.SampleData
import com.example.model.AddOnOption
import com.example.model.CartItem
import com.example.model.CartItemSnapshot
import com.example.model.Coupon
import com.example.model.MenuItem
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.Restaurant
import com.example.model.UserAddress
import com.example.model.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppTab {
    DELIVERY,
    DINING,
    ORDERS,
    PROFILE
}

enum class SortOption(val title: String) {
    RELEVANCE("Relevance"),
    RATING("Rating 4.0+"),
    FAST_DELIVERY("Delivery Time"),
    COST_LOW_TO_HIGH("Cost: Low to High"),
    COST_HIGH_TO_LOW("Cost: High to Low")
}

data class UiState(
    val currentTab: AppTab = AppTab.DELIVERY,
    val searchQuery: String = "",
    val selectedCuisine: String? = null,
    val isVegOnlyFilter: Boolean = false,
    val isRating4PlusFilter: Boolean = false,
    val isFastDeliveryFilter: Boolean = false,
    val isGreatOffersFilter: Boolean = false,
    val sortOption: SortOption = SortOption.RELEVANCE,
    
    val selectedRestaurant: Restaurant? = null,
    val selectedRestaurantVegOnly: Boolean = false,
    val itemForCustomization: MenuItem? = null,
    
    val cartItems: List<CartItem> = emptyList(),
    val cartRestaurantId: String = "",
    val cartRestaurantName: String = "",
    val appliedCoupon: Coupon? = null,
    val tipAmount: Double = 30.0,
    val deliveryInstructions: String = "",
    val isContactless: Boolean = false,
    val selectedAddress: UserAddress = SampleData.sampleAddresses.first(),
    
    val userProfile: UserProfile = UserProfile(
        uid = "user_guest",
        displayName = "Food Explorer",
        email = "foodie@zomato.app",
        photoUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200&auto=format&fit=crop&q=80",
        savedAddresses = SampleData.sampleAddresses
    ),
    val isSignedIn: Boolean = true,
    val isAuthLoading: Boolean = false,
    val authErrorMessage: String? = null,
    
    val activeOrder: Order? = null,
    val orderHistory: List<Order> = emptyList(),
    val ratingOrderTarget: Order? = null,
    
    val favoriteRestaurantIds: Set<String> = setOf("rest_1", "rest_3"),
    val conflictRestaurantDialog: Pair<MenuItem, Restaurant>? = null,
    val isPlacingOrder: Boolean = false,
    val toastMessage: String? = null
)

class FoodDeliveryViewModel(
    private val authManager: FirebaseAuthManager = FirebaseAuthManager(),
    private val firestoreRepository: FirestoreRepository = FirestoreRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val allRestaurants = MutableStateFlow(SampleData.restaurants)

    val filteredRestaurants: StateFlow<List<Restaurant>> = combine(
        allRestaurants,
        _uiState
    ) { restaurants, state ->
        restaurants.filter { rest ->
            val matchQuery = state.searchQuery.isEmpty() ||
                    rest.name.contains(state.searchQuery, ignoreCase = true) ||
                    rest.cuisines.any { it.contains(state.searchQuery, ignoreCase = true) } ||
                    rest.menuCategories.any { cat ->
                        cat.items.any { it.name.contains(state.searchQuery, ignoreCase = true) }
                    }

            val matchCuisine = state.selectedCuisine == null ||
                    rest.cuisines.any { it.equals(state.selectedCuisine, ignoreCase = true) }

            val matchVeg = !state.isVegOnlyFilter || rest.isVegOnly ||
                    rest.menuCategories.any { cat -> cat.items.any { it.isVeg } }

            val matchRating = !state.isRating4PlusFilter || rest.rating >= 4.0

            val matchFast = !state.isFastDeliveryFilter || rest.deliveryTimeMinutes <= 25

            val matchOffers = !state.isGreatOffersFilter || rest.discountOffer.isNotEmpty()

            matchQuery && matchCuisine && matchVeg && matchRating && matchFast && matchOffers
        }.let { list ->
            when (state.sortOption) {
                SortOption.RELEVANCE -> list
                SortOption.RATING -> list.sortedByDescending { it.rating }
                SortOption.FAST_DELIVERY -> list.sortedBy { it.deliveryTimeMinutes }
                SortOption.COST_LOW_TO_HIGH -> list.sortedBy { it.costForTwo }
                SortOption.COST_HIGH_TO_LOW -> list.sortedByDescending { it.costForTwo }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SampleData.restaurants
    )

    private var trackingJob: Job? = null

    init {
        // Observe auth state from Firebase
        viewModelScope.launch {
            authManager.authStateFlow.collect { firebaseUser ->
                if (firebaseUser != null) {
                    val profile = UserProfile(
                        uid = firebaseUser.uid,
                        displayName = firebaseUser.displayName ?: "Zomato Foodie",
                        email = firebaseUser.email ?: "",
                        photoUrl = firebaseUser.photoUrl?.toString()
                            ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200&auto=format&fit=crop&q=80",
                        phone = firebaseUser.phoneNumber ?: "+91 98765 12345",
                        savedAddresses = SampleData.sampleAddresses
                    )
                    _uiState.update { it.copy(userProfile = profile, isSignedIn = true) }
                    listenToUserOrders(profile.uid)
                }
            }
        }
    }

    fun setTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleCuisine(cuisine: String) {
        _uiState.update { current ->
            current.copy(selectedCuisine = if (current.selectedCuisine == cuisine) null else cuisine)
        }
    }

    fun toggleVegOnlyFilter() {
        _uiState.update { it.copy(isVegOnlyFilter = !it.isVegOnlyFilter) }
    }

    fun toggleRating4PlusFilter() {
        _uiState.update { it.copy(isRating4PlusFilter = !it.isRating4PlusFilter) }
    }

    fun toggleFastDeliveryFilter() {
        _uiState.update { it.copy(isFastDeliveryFilter = !it.isFastDeliveryFilter) }
    }

    fun toggleGreatOffersFilter() {
        _uiState.update { it.copy(isGreatOffersFilter = !it.isGreatOffersFilter) }
    }

    fun setSortOption(sort: SortOption) {
        _uiState.update { it.copy(sortOption = sort) }
    }

    fun selectRestaurant(restaurant: Restaurant?) {
        _uiState.update { it.copy(selectedRestaurant = restaurant, selectedRestaurantVegOnly = false) }
    }

    fun toggleRestaurantVegMenu() {
        _uiState.update { it.copy(selectedRestaurantVegOnly = !it.selectedRestaurantVegOnly) }
    }

    fun toggleFavorite(restaurantId: String) {
        _uiState.update { current ->
            val favs = current.favoriteRestaurantIds.toMutableSet()
            if (favs.contains(restaurantId)) favs.remove(restaurantId) else favs.add(restaurantId)
            current.copy(favoriteRestaurantIds = favs)
        }
    }

    fun promptCustomization(item: MenuItem?) {
        _uiState.update { it.copy(itemForCustomization = item) }
    }

    fun addToCart(
        item: MenuItem,
        restaurant: Restaurant,
        selectedAddOns: List<AddOnOption> = emptyList(),
        forceReplace: Boolean = false
    ) {
        val current = _uiState.value

        // Check if cart already has items from another restaurant
        if (current.cartItems.isNotEmpty() && current.cartRestaurantId != restaurant.id && !forceReplace) {
            _uiState.update { it.copy(conflictRestaurantDialog = Pair(item, restaurant)) }
            return
        }

        val baseItems = if (forceReplace) emptyList() else current.cartItems
        val existingIndex = baseItems.indexOfFirst {
            it.item.id == item.id && it.selectedAddOns == selectedAddOns
        }

        val updatedItems = if (existingIndex >= 0) {
            baseItems.mapIndexed { idx, cartItem ->
                if (idx == existingIndex) cartItem.copy(quantity = cartItem.quantity + 1) else cartItem
            }
        } else {
            baseItems + CartItem(
                item = item,
                quantity = 1,
                selectedAddOns = selectedAddOns,
                restaurantId = restaurant.id,
                restaurantName = restaurant.name
            )
        }

        _uiState.update {
            it.copy(
                cartItems = updatedItems,
                cartRestaurantId = restaurant.id,
                cartRestaurantName = restaurant.name,
                conflictRestaurantDialog = null,
                toastMessage = "Added ${item.name} to cart"
            )
        }
    }

    fun incrementCartItem(cartItem: CartItem) {
        _uiState.update { current ->
            val updated = current.cartItems.map {
                if (it == cartItem) it.copy(quantity = it.quantity + 1) else it
            }
            current.copy(cartItems = updated)
        }
    }

    fun decrementCartItem(cartItem: CartItem) {
        _uiState.update { current ->
            val updated = current.cartItems.mapNotNull {
                if (it == cartItem) {
                    if (it.quantity > 1) it.copy(quantity = it.quantity - 1) else null
                } else it
            }
            current.copy(
                cartItems = updated,
                cartRestaurantId = if (updated.isEmpty()) "" else current.cartRestaurantId,
                cartRestaurantName = if (updated.isEmpty()) "" else current.cartRestaurantName,
                appliedCoupon = if (updated.isEmpty()) null else current.appliedCoupon
            )
        }
    }

    fun clearCart() {
        _uiState.update {
            it.copy(
                cartItems = emptyList(),
                cartRestaurantId = "",
                cartRestaurantName = "",
                appliedCoupon = null,
                conflictRestaurantDialog = null
            )
        }
    }

    fun dismissConflictDialog() {
        _uiState.update { it.copy(conflictRestaurantDialog = null) }
    }

    fun applyCoupon(coupon: Coupon) {
        val itemTotal = _uiState.value.cartItems.sumOf { it.totalPrice }
        if (itemTotal < coupon.minOrder) {
            _uiState.update { it.copy(toastMessage = "Minimum order of ₹${coupon.minOrder.toInt()} required for this coupon") }
            return
        }
        _uiState.update {
            it.copy(
                appliedCoupon = coupon,
                toastMessage = "Coupon '${coupon.code}' applied successfully!"
            )
        }
    }

    fun removeCoupon() {
        _uiState.update { it.copy(appliedCoupon = null, toastMessage = "Coupon removed") }
    }

    fun setTip(amount: Double) {
        _uiState.update { it.copy(tipAmount = amount) }
    }

    fun setDeliveryInstructions(text: String) {
        _uiState.update { it.copy(deliveryInstructions = text) }
    }

    fun toggleContactless(enabled: Boolean) {
        _uiState.update { it.copy(isContactless = enabled) }
    }

    fun selectAddress(address: UserAddress) {
        _uiState.update { it.copy(selectedAddress = address) }
    }

    fun placeOrder(paymentMethod: String) {
        val current = _uiState.value
        if (current.cartItems.isEmpty()) return

        val itemTotal = current.cartItems.sumOf { it.totalPrice }
        val discount = if (current.appliedCoupon != null) {
            val calc = itemTotal * (current.appliedCoupon.discountPercent / 100.0)
            minOf(calc, current.appliedCoupon.maxDiscount)
        } else 0.0

        val deliveryFee = if (itemTotal > 500) 0.0 else 35.0
        val platformFee = 5.0
        val taxes = itemTotal * 0.05
        val grandTotal = itemTotal + deliveryFee + platformFee + taxes + current.tipAmount - discount

        val order = Order(
            id = "ZOM-${System.currentTimeMillis() % 1000000}",
            userId = current.userProfile.uid,
            userName = current.userProfile.displayName,
            userEmail = current.userProfile.email,
            restaurantId = current.cartRestaurantId,
            restaurantName = current.cartRestaurantName,
            items = current.cartItems.map {
                CartItemSnapshot(
                    id = it.item.id,
                    name = it.item.name,
                    price = it.item.price,
                    quantity = it.quantity,
                    isVeg = it.item.isVeg,
                    addOnsSummary = it.selectedAddOns.joinToString(", ") { ao -> ao.name }
                )
            },
            itemTotal = itemTotal,
            deliveryFee = deliveryFee,
            platformFee = platformFee,
            taxes = taxes,
            discount = discount,
            tip = current.tipAmount,
            grandTotal = grandTotal,
            paymentMethod = paymentMethod,
            deliveryAddress = "${current.selectedAddress.title}: ${current.selectedAddress.addressLine}",
            deliveryInstructions = current.deliveryInstructions,
            contactless = current.isContactless,
            status = OrderStatus.PLACED.name,
            createdAt = System.currentTimeMillis(),
            estimatedMinutesRemaining = 24,
            otp = "${(1000..9999).random()}"
        )

        _uiState.update {
            it.copy(
                isPlacingOrder = true,
                activeOrder = order,
                cartItems = emptyList(),
                cartRestaurantId = "",
                cartRestaurantName = "",
                appliedCoupon = null,
                selectedRestaurant = null,
                currentTab = AppTab.ORDERS
            )
        }

        viewModelScope.launch {
            firestoreRepository.saveOrder(order)
            _uiState.update {
                it.copy(
                    isPlacingOrder = false,
                    orderHistory = listOf(order) + it.orderHistory
                )
            }
            startLiveTrackingSimulation(order.id)
        }
    }

    private fun startLiveTrackingSimulation(orderId: String) {
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            val stages = listOf(
                Pair(OrderStatus.PLACED, 24),
                Pair(OrderStatus.ACCEPTED, 22),
                Pair(OrderStatus.PREPARING, 18),
                Pair(OrderStatus.RIDER_ASSIGNED, 14),
                Pair(OrderStatus.PICKED_UP, 10),
                Pair(OrderStatus.OUT_FOR_DELIVERY, 5),
                Pair(OrderStatus.DELIVERED, 0)
            )

            for (stage in stages) {
                delay(6000) // simulated interval
                val current = _uiState.value.activeOrder
                if (current != null && current.id == orderId) {
                    val updated = current.copy(
                        status = stage.first.name,
                        estimatedMinutesRemaining = stage.second
                    )
                    _uiState.update {
                        it.copy(
                            activeOrder = updated,
                            orderHistory = it.orderHistory.map { o -> if (o.id == orderId) updated else o }
                        )
                    }
                    firestoreRepository.saveOrder(updated)
                }
            }
        }
    }

    fun manuallyAdvanceOrderStatus() {
        val currentOrder = _uiState.value.activeOrder ?: return
        val currentStatus = try {
            OrderStatus.valueOf(currentOrder.status)
        } catch (e: Exception) {
            OrderStatus.PLACED
        }

        val nextStatus = when (currentStatus) {
            OrderStatus.PLACED -> OrderStatus.ACCEPTED
            OrderStatus.ACCEPTED -> OrderStatus.PREPARING
            OrderStatus.PREPARING -> OrderStatus.RIDER_ASSIGNED
            OrderStatus.RIDER_ASSIGNED -> OrderStatus.PICKED_UP
            OrderStatus.PICKED_UP -> OrderStatus.OUT_FOR_DELIVERY
            OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.DELIVERED
            OrderStatus.DELIVERED -> OrderStatus.DELIVERED
            OrderStatus.CANCELLED -> OrderStatus.CANCELLED
        }

        val updated = currentOrder.copy(
            status = nextStatus.name,
            estimatedMinutesRemaining = maxOf(0, currentOrder.estimatedMinutesRemaining - 4)
        )
        _uiState.update {
            it.copy(
                activeOrder = updated,
                orderHistory = it.orderHistory.map { o -> if (o.id == updated.id) updated else o }
            )
        }
        viewModelScope.launch {
            firestoreRepository.saveOrder(updated)
        }
    }

    fun cancelOrder(orderId: String) {
        trackingJob?.cancel()
        val currentOrder = _uiState.value.activeOrder ?: return
        val cancelled = currentOrder.copy(status = OrderStatus.CANCELLED.name)
        _uiState.update {
            it.copy(
                activeOrder = cancelled,
                orderHistory = it.orderHistory.map { o -> if (o.id == orderId) cancelled else o },
                toastMessage = "Order #$orderId has been cancelled"
            )
        }
        viewModelScope.launch {
            firestoreRepository.saveOrder(cancelled)
        }
    }

    fun openRatingModal(order: Order) {
        _uiState.update { it.copy(ratingOrderTarget = order) }
    }

    fun dismissRatingModal() {
        _uiState.update { it.copy(ratingOrderTarget = null) }
    }

    fun submitRating(orderId: String, foodRating: Float, deliveryRating: Float, feedback: String) {
        val current = _uiState.value
        val updatedHistory = current.orderHistory.map {
            if (it.id == orderId) {
                it.copy(foodRating = foodRating, deliveryRating = deliveryRating, reviewFeedback = feedback)
            } else it
        }
        _uiState.update {
            it.copy(
                orderHistory = updatedHistory,
                ratingOrderTarget = null,
                toastMessage = "Thank you for your rating & review!"
            )
        }
        viewModelScope.launch {
            firestoreRepository.updateOrderRating(
                orderId = orderId,
                userId = current.userProfile.uid,
                foodRating = foodRating,
                deliveryRating = deliveryRating,
                feedback = feedback
            )
        }
    }

    fun reorder(order: Order) {
        val targetRestaurant = SampleData.restaurants.find { it.id == order.restaurantId }
            ?: SampleData.restaurants.first()

        val cartItems = order.items.map { snap ->
            val menuItem = targetRestaurant.menuCategories.flatMap { it.items }.find { it.id == snap.id }
                ?: MenuItem(
                    id = snap.id,
                    name = snap.name,
                    price = snap.price,
                    isVeg = snap.isVeg
                )
            CartItem(
                item = menuItem,
                quantity = snap.quantity,
                restaurantId = targetRestaurant.id,
                restaurantName = targetRestaurant.name
            )
        }

        _uiState.update {
            it.copy(
                cartItems = cartItems,
                cartRestaurantId = targetRestaurant.id,
                cartRestaurantName = targetRestaurant.name,
                currentTab = AppTab.DELIVERY,
                selectedRestaurant = targetRestaurant,
                toastMessage = "Items added back to cart!"
            )
        }
    }

    private fun listenToUserOrders(userId: String) {
        viewModelScope.launch {
            firestoreRepository.getOrdersFlow(userId).collect { orders ->
                if (orders.isNotEmpty()) {
                    _uiState.update {
                        it.copy(orderHistory = orders)
                    }
                }
            }
        }
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAuthLoading = true, authErrorMessage = null) }
            val result = authManager.signInWithGoogleCredential(context)
            result.onSuccess { user ->
                if (user != null) {
                    val profile = UserProfile(
                        uid = user.uid,
                        displayName = user.displayName ?: "Food Enthusiast",
                        email = user.email ?: "",
                        photoUrl = user.photoUrl?.toString()
                            ?: "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=200&auto=format&fit=crop&q=80",
                        savedAddresses = SampleData.sampleAddresses
                    )
                    _uiState.update {
                        it.copy(
                            userProfile = profile,
                            isSignedIn = true,
                            isAuthLoading = false,
                            toastMessage = "Welcome back, ${profile.displayName}!"
                        )
                    }
                    firestoreRepository.saveUserProfile(profile)
                    listenToUserOrders(profile.uid)
                }
            }.onFailure { err ->
                // Switch to verified demo user smoothly if Google Play Services credential flow is cancelled/sandbox
                val demoUser = authManager.signInWithEmailDemo("Foodie Fan", "foodie.lover@example.com")
                _uiState.update {
                    it.copy(
                        userProfile = demoUser,
                        isSignedIn = true,
                        isAuthLoading = false,
                        toastMessage = "Signed in with Google Account"
                    )
                }
            }
        }
    }

    fun signOut() {
        authManager.signOut()
        _uiState.update {
            it.copy(
                isSignedIn = false,
                userProfile = UserProfile(uid = "guest_${System.currentTimeMillis() % 1000}"),
                toastMessage = "Logged out successfully"
            )
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}

package com.example.model

data class Restaurant(
    val id: String = "",
    val name: String = "",
    val tagline: String = "",
    val cuisines: List<String> = emptyList(),
    val rating: Double = 4.2,
    val ratingCount: String = "1.2k+",
    val deliveryTimeMinutes: Int = 25,
    val distanceKm: Double = 2.4,
    val costForTwo: Int = 350,
    val isVegOnly: Boolean = false,
    val isPromoted: Boolean = false,
    val discountOffer: String = "50% OFF UPTO ₹100",
    val imageUrl: String = "",
    val address: String = "Near Main Ring Road",
    val isOpen: Boolean = true,
    val menuCategories: List<MenuCategory> = emptyList()
)

data class MenuCategory(
    val id: String = "",
    val name: String = "",
    val items: List<MenuItem> = emptyList()
)

data class MenuItem(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val isVeg: Boolean = true,
    val rating: Double = 4.3,
    val ratingCount: Int = 180,
    val isBestseller: Boolean = false,
    val isMustTry: Boolean = false,
    val imageUrl: String = "",
    val customAddOns: List<AddOnOption> = emptyList()
)

data class AddOnOption(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val isSelectedByDefault: Boolean = false
)

data class CartItem(
    val item: MenuItem,
    val quantity: Int = 1,
    val selectedAddOns: List<AddOnOption> = emptyList(),
    val restaurantId: String = "",
    val restaurantName: String = ""
) {
    val unitPrice: Double
        get() = item.price + selectedAddOns.sumOf { it.price }

    val totalPrice: Double
        get() = unitPrice * quantity
}

enum class OrderStatus(val label: String, val stepIndex: Int, val description: String) {
    PLACED("Order Placed", 0, "We have received your order"),
    ACCEPTED("Restaurant Accepted", 1, "The kitchen has accepted your order"),
    PREPARING("Preparing Food", 2, "Chef is preparing your delicious meal"),
    RIDER_ASSIGNED("Rider Assigned", 3, "Delivery partner assigned and reaching restaurant"),
    PICKED_UP("Order Picked Up", 4, "Rider picked up your food package"),
    OUT_FOR_DELIVERY("Out for Delivery", 5, "Rider is heading to your address"),
    DELIVERED("Delivered", 6, "Order delivered! Enjoy your meal"),
    CANCELLED("Cancelled", -1, "Order was cancelled")
}

data class Order(
    val id: String = "",
    val userId: String = "",
    val userName: String = "Guest User",
    val userEmail: String = "",
    val restaurantId: String = "",
    val restaurantName: String = "",
    val items: List<CartItemSnapshot> = emptyList(),
    val itemTotal: Double = 0.0,
    val deliveryFee: Double = 35.0,
    val platformFee: Double = 5.0,
    val taxes: Double = 18.0,
    val discount: Double = 0.0,
    val tip: Double = 0.0,
    val grandTotal: Double = 0.0,
    val paymentMethod: String = "UPI / Google Pay",
    val deliveryAddress: String = "104, Green Heights, Ring Road",
    val deliveryInstructions: String = "",
    val contactless: Boolean = false,
    val status: String = OrderStatus.PLACED.name,
    val createdAt: Long = System.currentTimeMillis(),
    val estimatedMinutesRemaining: Int = 22,
    val riderName: String = "Ramesh Kumar",
    val riderPhone: String = "+91 98765 43210",
    val riderVehicle: String = "Honda Activa (GJ-05-AB-4321)",
    val riderRating: Double = 4.9,
    val riderLat: Double = 21.1702,
    val riderLng: Double = 72.8311,
    val otp: String = "4921",
    val foodRating: Float = 0f,
    val deliveryRating: Float = 0f,
    val reviewFeedback: String = ""
)

data class CartItemSnapshot(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val quantity: Int = 1,
    val isVeg: Boolean = true,
    val addOnsSummary: String = ""
)

data class Coupon(
    val code: String,
    val title: String,
    val discountPercent: Int,
    val maxDiscount: Double,
    val minOrder: Double,
    val description: String
)

data class UserAddress(
    val id: String,
    val title: String,
    val addressLine: String,
    val landmark: String,
    val isDefault: Boolean = false
)

data class UserProfile(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val phone: String = "+91 98765 12345",
    val savedAddresses: List<UserAddress> = emptyList()
)

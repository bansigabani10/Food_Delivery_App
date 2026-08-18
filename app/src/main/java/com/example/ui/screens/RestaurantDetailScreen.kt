package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.MenuItem
import com.example.model.Restaurant
import com.example.ui.components.CustomizationBottomSheet
import com.example.ui.components.MenuItemCard
import com.example.ui.components.PromotionalOfferTag
import com.example.ui.components.PromotionalTagStyle
import com.example.ui.components.RatingChip
import com.example.ui.components.RestaurantConflictDialog
import com.example.ui.components.VegNonVegIndicator
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DiscountBlue
import com.example.ui.theme.DiscountBlueBg
import com.example.ui.theme.RatingGreen
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VegGreen
import com.example.ui.theme.VegGreenBg
import com.example.ui.theme.VibrantPrimaryGradient
import com.example.ui.theme.ZomatoRed
import com.example.viewmodel.FoodDeliveryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailScreen(
    restaurant: Restaurant,
    viewModel: FoodDeliveryViewModel,
    onBack: () -> Unit,
    onNavigateToCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val isFav = uiState.favoriteRestaurantIds.contains(restaurant.id)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = if (uiState.cartItems.isNotEmpty()) 90.dp else 16.dp)
        ) {
            // 1. Top Bar / Hero Image
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    AsyncImage(
                        model = restaurant.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=800" },
                        contentDescription = restaurant.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    // Navigation action buttons over image
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 36.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = TextPrimary
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = { viewModel.toggleFavorite(restaurant.id) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(Color.White.copy(alpha = 0.9f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Favorite",
                                    tint = if (isFav) ZomatoRed else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // 2. Restaurant Info Card (Overlapping)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = restaurant.name,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = restaurant.cuisines.joinToString(", "),
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = restaurant.address,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }

                            RatingChip(rating = restaurant.rating, ratingCount = restaurant.ratingCount)
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = BorderLight)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "⏱️ ${restaurant.deliveryTimeMinutes} mins • ${restaurant.distanceKm} km",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "₹${restaurant.costForTwo} for two",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextSecondary
                            )
                        }

                        if (restaurant.discountOffer.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            PromotionalOfferTag(
                                offerText = "${restaurant.discountOffer} • Use code WELCOME50",
                                couponCode = "APPLY",
                                style = PromotionalTagStyle.CARD_BOTTOM_STRIP,
                                modifier = Modifier.clip(RoundedCornerShape(10.dp))
                            )
                        }
                    }
                }
            }

            // 3. Veg Only Filter Switch
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        VegNonVegIndicator(isVeg = true, size = 16)
                        Text(
                            text = "Veg Only",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    }

                    Switch(
                        checked = uiState.selectedRestaurantVegOnly,
                        onCheckedChange = { viewModel.toggleRestaurantVegMenu() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = VegGreen,
                            uncheckedThumbColor = Color.White,
                            uncheckedTrackColor = Color.LightGray
                        )
                    )
                }
            }

            // 4. Menu Categories & Items
            restaurant.menuCategories.forEach { category ->
                val filteredItems = category.items.filter {
                    !uiState.selectedRestaurantVegOnly || it.isVeg
                }

                if (filteredItems.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(top = 10.dp, bottom = 4.dp)
                        ) {
                            Text(
                                text = "${category.name} (${filteredItems.size})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimary
                            )
                        }
                    }

                    items(filteredItems) { menuItem ->
                        val inCartQty = uiState.cartItems
                            .filter { it.item.id == menuItem.id && it.restaurantId == restaurant.id }
                            .sumOf { it.quantity }

                        val cartItem = uiState.cartItems.find {
                            it.item.id == menuItem.id && it.restaurantId == restaurant.id
                        }

                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            MenuItemCard(
                                item = menuItem,
                                quantityInCart = inCartQty,
                                onAdd = {
                                    if (menuItem.customAddOns.isNotEmpty()) {
                                        viewModel.promptCustomization(menuItem)
                                    } else {
                                        viewModel.addToCart(menuItem, restaurant)
                                    }
                                },
                                onIncrement = {
                                    if (cartItem != null) {
                                        viewModel.incrementCartItem(cartItem)
                                    } else {
                                        viewModel.addToCart(menuItem, restaurant)
                                    }
                                },
                                onDecrement = {
                                    if (cartItem != null) {
                                        viewModel.decrementCartItem(cartItem)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Customization Bottom Sheet
        if (uiState.itemForCustomization != null) {
            CustomizationBottomSheet(
                item = uiState.itemForCustomization!!,
                onDismiss = { viewModel.promptCustomization(null) },
                onConfirm = { selectedAddOns ->
                    val item = uiState.itemForCustomization!!
                    viewModel.addToCart(item, restaurant, selectedAddOns)
                    viewModel.promptCustomization(null)
                }
            )
        }

        // Conflict Restaurant Dialog
        if (uiState.conflictRestaurantDialog != null) {
            val (conflictItem, conflictRest) = uiState.conflictRestaurantDialog!!
            RestaurantConflictDialog(
                newRestaurantName = conflictRest.name,
                onReplaceCart = {
                    viewModel.addToCart(conflictItem, conflictRest, forceReplace = true)
                },
                onCancel = {
                    viewModel.dismissConflictDialog()
                }
            )
        }

        // Floating Bottom Cart Bar
        AnimatedVisibility(
            visible = uiState.cartItems.isNotEmpty(),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            val totalItems = uiState.cartItems.sumOf { it.quantity }
            val itemTotal = uiState.cartItems.sumOf { it.totalPrice }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(VibrantPrimaryGradient)
                    .clickable(onClick = onNavigateToCart)
                    .testTag("floating_cart_bar")
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "$totalItems ${if (totalItems == 1) "ITEM" else "ITEMS"} ADDED",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "₹${itemTotal.toInt()} plus taxes",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "View Cart",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowRight,
                            contentDescription = "Go to cart",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}

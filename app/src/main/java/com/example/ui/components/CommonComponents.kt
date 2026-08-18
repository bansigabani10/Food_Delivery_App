package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.AddOnOption
import com.example.model.CartItem
import com.example.model.Coupon
import com.example.model.MenuItem
import com.example.model.Order
import com.example.model.Restaurant
import com.example.ui.theme.BorderLight
import com.example.ui.theme.BorderMedium
import com.example.ui.theme.DiscountBlue
import com.example.ui.theme.DiscountBlueBg
import com.example.ui.theme.NonVegRed
import com.example.ui.theme.RatingGold
import com.example.ui.theme.RatingGreen
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VegGreen
import com.example.ui.theme.VegGreenBg
import com.example.ui.theme.VibrantAmberBg
import com.example.ui.theme.VibrantBlueGradient
import com.example.ui.theme.VibrantGoldGradient
import com.example.ui.theme.VibrantGreenGradient
import com.example.ui.theme.VibrantPrimaryGradient
import com.example.ui.theme.ZomatoRed
import com.example.ui.theme.ZomatoRedLight

@Composable
fun VegNonVegIndicator(
    isVeg: Boolean,
    modifier: Modifier = Modifier,
    size: Int = 16
) {
    val borderColor = if (isVeg) VegGreen else NonVegRed
    val dotColor = if (isVeg) VegGreen else NonVegRed
    Box(
        modifier = modifier
            .size(size.dp)
            .border(1.5.dp, borderColor, RoundedCornerShape(3.dp))
            .background(Color.White, RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (isVeg) {
            Box(
                modifier = Modifier
                    .size((size * 0.55).dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
        } else {
            // Triangle for non-veg indicator
            Canvas(modifier = Modifier.size((size * 0.55).dp)) {
                val path = Path().apply {
                    moveTo(this@Canvas.size.width / 2f, 0f)
                    lineTo(this@Canvas.size.width, this@Canvas.size.height)
                    lineTo(0f, this@Canvas.size.height)
                    close()
                }
                drawPath(path, color = dotColor)
            }
        }
    }
}

@Composable
fun RatingChip(
    rating: Double,
    ratingCount: String = "",
    modifier: Modifier = Modifier
) {
    Surface(
        color = RatingGreen,
        shape = RoundedCornerShape(6.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = String.format("%.1f", rating),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(11.dp)
            )
            if (ratingCount.isNotEmpty()) {
                Text(
                    text = "($ratingCount)",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 10.sp
                )
            }
        }
    }
}

enum class PromotionalTagStyle {
    /**
     * Elegant vibrant gradient ribbon overlay on top of restaurant cover image
     */
    IMAGE_OVERLAY,

    /**
     * High-visibility card bottom strip with voucher code callout
     */
    CARD_BOTTOM_STRIP,

    /**
     * Compact pill chip with offer icon and discount
     */
    COMPACT_CHIP,

    /**
     * Rounded accent badge
     */
    ACCENT_RIBBON
}

@Composable
fun PromotionalOfferTag(
    offerText: String,
    modifier: Modifier = Modifier,
    couponCode: String = "",
    style: PromotionalTagStyle = PromotionalTagStyle.IMAGE_OVERLAY
) {
    if (offerText.isBlank()) return

    val isGoldDeal = offerText.contains("GOLD", ignoreCase = true) || offerText.contains("VIP", ignoreCase = true)
    val isFlatDeal = offerText.contains("FLAT", ignoreCase = true) || offerText.contains("₹", ignoreCase = true)
    val isFreeDelivery = offerText.contains("FREE DELIVERY", ignoreCase = true) || offerText.contains("FREE", ignoreCase = true)

    val gradient = when {
        isGoldDeal -> VibrantGoldGradient
        isFreeDelivery -> VibrantGreenGradient
        isFlatDeal -> VibrantBlueGradient
        else -> Brush.horizontalGradient(listOf(Color(0xFF2563EB), Color(0xFF4F46E5)))
    }

    when (style) {
        PromotionalTagStyle.IMAGE_OVERLAY -> {
            Surface(
                modifier = modifier.testTag("promotional_offer_tag_overlay"),
                shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp),
                color = Color.Transparent,
                shadowElevation = 3.dp
            ) {
                Box(
                    modifier = Modifier
                        .background(gradient)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalOffer,
                            contentDescription = "Promotional Offer",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = offerText.uppercase(),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.3.sp
                        )
                    }
                }
            }
        }

        PromotionalTagStyle.CARD_BOTTOM_STRIP -> {
            Surface(
                modifier = modifier
                    .fillMaxWidth()
                    .testTag("promotional_offer_tag_strip"),
                shape = RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp),
                color = DiscountBlueBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(DiscountBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LocalOffer,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = offerText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DiscountBlue,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (couponCode.isNotEmpty()) {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(4.dp),
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, DiscountBlue.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = couponCode.uppercase(),
                                color = DiscountBlue,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        PromotionalTagStyle.COMPACT_CHIP -> {
            Surface(
                modifier = modifier.testTag("promotional_offer_tag_chip"),
                shape = RoundedCornerShape(6.dp),
                color = if (isGoldDeal) VibrantAmberBg else DiscountBlueBg,
                border = androidx.compose.foundation.BorderStroke(
                    0.8.dp,
                    if (isGoldDeal) RatingGold.copy(alpha = 0.4f) else DiscountBlue.copy(alpha = 0.3f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalOffer,
                        contentDescription = null,
                        tint = if (isGoldDeal) RatingGold else DiscountBlue,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = offerText,
                        color = if (isGoldDeal) Color(0xFFB45309) else DiscountBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        PromotionalTagStyle.ACCENT_RIBBON -> {
            Box(
                modifier = modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(gradient)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
                    .testTag("promotional_offer_tag_ribbon")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalOffer,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = offerText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
fun RestaurantCard(
    restaurant: Restaurant,
    isFavorite: Boolean,
    onFavoriteToggle: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("restaurant_card_${restaurant.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Cover Image + Badges
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                AsyncImage(
                    model = restaurant.imageUrl.ifEmpty { "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?w=800" },
                    contentDescription = restaurant.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentScale = ContentScale.Crop
                )

                // Dark gradient overlay at bottom
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                            )
                        )
                )

                // Promoted tag
                if (restaurant.isPromoted) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(bottomEnd = 8.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "Promoted",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                // Favorite heart button
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(36.dp)
                        .background(Color.White.copy(alpha = 0.85f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) ZomatoRed else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Promotional discount offer overlay badge at bottom left
                if (restaurant.discountOffer.isNotEmpty()) {
                    PromotionalOfferTag(
                        offerText = restaurant.discountOffer,
                        style = PromotionalTagStyle.IMAGE_OVERLAY,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(bottom = 8.dp)
                    )
                }

                // Time / Distance chip at bottom right
                Surface(
                    color = Color.White.copy(alpha = 0.95f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${restaurant.deliveryTimeMinutes} mins • ${restaurant.distanceKm} km",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Restaurant Info
            Column(modifier = Modifier.padding(top = 12.dp, start = 14.dp, end = 14.dp, bottom = if (restaurant.discountOffer.isNotEmpty()) 10.dp else 14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = restaurant.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    RatingChip(rating = restaurant.rating, ratingCount = restaurant.ratingCount)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = restaurant.cuisines.joinToString(", "),
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "₹${restaurant.costForTwo} for two",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )

                    if (restaurant.isVegOnly) {
                        Surface(
                            color = VegGreenBg,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "PURE VEG",
                                color = VegGreen,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // In-Card Promotional Offer Strip at bottom
            if (restaurant.discountOffer.isNotEmpty()) {
                Divider(color = BorderLight)
                PromotionalOfferTag(
                    offerText = restaurant.discountOffer,
                    couponCode = "SAVE MORE",
                    style = PromotionalTagStyle.CARD_BOTTOM_STRIP
                )
            }
        }
    }
}

@Composable
fun MenuItemCard(
    item: MenuItem,
    quantityInCart: Int,
    onAdd: () -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .testTag("menu_item_${item.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left content: Info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VegNonVegIndicator(isVeg = item.isVeg)
                    if (item.isBestseller) {
                        Surface(
                            color = Color(0xFFFFF3CD),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "★ BESTSELLER",
                                color = Color(0xFF856404),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = item.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "₹${item.price.toInt()}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )

                if (item.ratingCount > 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = RatingGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${item.rating} (${item.ratingCount})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = RatingGreen
                        )
                    }
                }

                if (item.description.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = item.description,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.customAddOns.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Customisable",
                        fontSize = 11.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Right content: Dish image + Add / Stepper Button
            Box(
                modifier = Modifier
                    .width(115.dp)
                    .height(115.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (item.imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = item.imageUrl,
                        contentDescription = item.name,
                        modifier = Modifier
                            .size(115.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(115.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF0F0F0)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (item.isVeg) "🥗" else "🍗",
                            fontSize = 36.sp
                        )
                    }
                }

                // Add button / Stepper overlapping image bottom
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    shadowElevation = 3.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZomatoRed.copy(alpha = 0.4f)),
                    modifier = Modifier.padding(bottom = 2.dp)
                ) {
                    if (quantityInCart == 0) {
                        Row(
                            modifier = Modifier
                                .clickable(onClick = onAdd)
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                                .testTag("add_item_btn_${item.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "ADD",
                                color = ZomatoRed,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .testTag("stepper_${item.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onDecrement,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "Decrease",
                                    tint = ZomatoRed,
                                    modifier = Modifier.size(14.dp)
                                )
                            }

                            Text(
                                text = "$quantityInCart",
                                fontWeight = FontWeight.Bold,
                                color = ZomatoRed,
                                fontSize = 13.sp
                            )

                            IconButton(
                                onClick = onIncrement,
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Increase",
                                    tint = ZomatoRed,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationBottomSheet(
    item: MenuItem,
    onDismiss: () -> Unit,
    onConfirm: (List<AddOnOption>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val selectedOptions = remember {
        mutableStateOf(item.customAddOns.filter { it.isSelectedByDefault }.toSet())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Customize ${item.name}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Select your choices & add-ons",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Close")
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp), color = BorderLight)

            Text(
                text = "Add-ons & Extras",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            item.customAddOns.forEach { option ->
                val isSelected = selectedOptions.value.contains(option)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val current = selectedOptions.value.toMutableSet()
                            if (isSelected) current.remove(option) else current.add(option)
                            selectedOptions.value = current
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                val current = selectedOptions.value.toMutableSet()
                                if (checked) current.add(option) else current.remove(option)
                                selectedOptions.value = current
                            },
                            colors = CheckboxDefaults.colors(checkedColor = ZomatoRed)
                        )
                        Text(
                            text = option.name,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "+₹${option.price.toInt()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val total = item.price + selectedOptions.value.sumOf { it.price }

            Button(
                onClick = { onConfirm(selectedOptions.value.toList()) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_customization_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ZomatoRed)
            ) {
                Text(
                    text = "Add to Cart • ₹${total.toInt()}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun RestaurantConflictDialog(
    newRestaurantName: String,
    onReplaceCart: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            Text(
                text = "Replace cart item?",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Text(
                text = "Your cart already contains dishes from another restaurant. Do you want to reset your cart and add dishes from $newRestaurantName instead?",
                fontSize = 14.sp,
                color = TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onReplaceCart,
                colors = ButtonDefaults.buttonColors(containerColor = ZomatoRed)
            ) {
                Text("Replace Cart")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Cancel", color = TextSecondary)
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = Color.White
    )
}

@Composable
fun OrderRatingDialog(
    order: Order,
    onDismiss: () -> Unit,
    onSubmit: (foodRating: Float, deliveryRating: Float, feedback: String) -> Unit
) {
    var foodRating by remember { mutableFloatStateOf(5f) }
    var deliveryRating by remember { mutableFloatStateOf(5f) }
    var feedback by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "Rate your experience",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = order.restaurantName,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "How was the food?",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { foodRating = star.toFloat() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (foodRating >= star) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star stars",
                                tint = if (foodRating >= star) Color(0xFFF4A100) else Color.Gray,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Delivery by ${order.riderName}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { deliveryRating = star.toFloat() },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (deliveryRating >= star) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star stars",
                                tint = if (deliveryRating >= star) RatingGreen else Color.Gray,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = feedback,
                    onValueChange = { feedback = it },
                    label = { Text("Write a review (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(foodRating, deliveryRating, feedback) },
                colors = ButtonDefaults.buttonColors(containerColor = ZomatoRed),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Submit Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later", color = TextSecondary)
            }
        },
        shape = RoundedCornerShape(18.dp),
        containerColor = Color.White
    )
}

@Composable
fun LiveDeliveryMapCanvas(
    progressFraction: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseRadius"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFE8ECEF))
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val width = size.width
            val height = size.height

            // Background subtle grid/roads
            val gridPaintColor = Color(0xFFD3D9DE)
            drawLine(gridPaintColor, Offset(0f, height * 0.35f), Offset(width, height * 0.35f), strokeWidth = 8f)
            drawLine(gridPaintColor, Offset(0f, height * 0.7f), Offset(width, height * 0.7f), strokeWidth = 6f)
            drawLine(gridPaintColor, Offset(width * 0.25f, 0f), Offset(width * 0.25f, height), strokeWidth = 8f)
            drawLine(gridPaintColor, Offset(width * 0.65f, 0f), Offset(width * 0.65f, height), strokeWidth = 7f)

            // Start (Restaurant) and End (Customer Home) points
            val startPoint = Offset(width * 0.15f, height * 0.75f)
            val controlPoint = Offset(width * 0.5f, height * 0.15f)
            val endPoint = Offset(width * 0.85f, height * 0.45f)

            // Curved delivery route
            val routePath = Path().apply {
                moveTo(startPoint.x, startPoint.y)
                quadraticBezierTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)
            }

            // Draw route shadow & dash
            drawPath(
                path = routePath,
                color = ZomatoRed.copy(alpha = 0.35f),
                style = Stroke(
                    width = 10f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
                )
            )

            // Draw completed route solid
            drawPath(
                path = routePath,
                color = ZomatoRed,
                style = Stroke(width = 4f)
            )

            // Compute current rider position along quadratic bezier
            val t = progressFraction.coerceIn(0.05f, 0.95f)
            val riderX = (1 - t) * (1 - t) * startPoint.x + 2 * (1 - t) * t * controlPoint.x + t * t * endPoint.x
            val riderY = (1 - t) * (1 - t) * startPoint.y + 2 * (1 - t) * t * controlPoint.y + t * t * endPoint.y

            // Draw Restaurant Marker (Red Cloche)
            drawCircle(color = ZomatoRed.copy(alpha = 0.2f), radius = 18f, center = startPoint)
            drawCircle(color = ZomatoRed, radius = 10f, center = startPoint)
            drawCircle(color = Color.White, radius = 4f, center = startPoint)

            // Draw Home Marker (Green Pin)
            drawCircle(color = RatingGreen.copy(alpha = 0.2f), radius = 18f, center = endPoint)
            drawCircle(color = RatingGreen, radius = 10f, center = endPoint)
            drawCircle(color = Color.White, radius = 4f, center = endPoint)

            // Draw Live Rider Pulse Wave
            drawCircle(
                color = ZomatoRed.copy(alpha = (1f - (pulseRadius / 28f)).coerceIn(0f, 0.8f)),
                radius = pulseRadius,
                center = Offset(riderX, riderY)
            )

            // Rider Core Marker
            drawCircle(color = Color.White, radius = 14f, center = Offset(riderX, riderY))
            drawCircle(color = ZomatoRed, radius = 10f, center = Offset(riderX, riderY))
            drawCircle(color = Color.White, radius = 4f, center = Offset(riderX, riderY))
        }

        // Overlay labels
        Surface(
            color = Color.White.copy(alpha = 0.9f),
            shape = RoundedCornerShape(6.dp),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(RatingGreen)
                )
                Text(
                    text = "LIVE GPS TRACKING",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
        }
    }
}

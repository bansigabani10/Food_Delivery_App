package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.Restaurant
import com.example.ui.components.PromotionalOfferTag
import com.example.ui.components.PromotionalTagStyle
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.RatingGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.ZomatoRed
import com.example.viewmodel.FoodDeliveryViewModel

data class DiningSpot(
    val id: String,
    val name: String,
    val cuisines: String,
    val location: String,
    val rating: Double,
    val costForTwo: Int,
    val offer: String,
    val imageUrl: String
)

@Composable
fun DiningExploreScreen(
    viewModel: FoodDeliveryViewModel,
    onSelectRestaurant: (Restaurant) -> Unit,
    modifier: Modifier = Modifier
) {
    val diningSpots = listOf(
        DiningSpot(
            id = "ds_1",
            name = "Skyline Rooftop Lounge & Bar",
            cuisines = "Continental, North Indian, Cocktails",
            location = "VIP Road, Rooftop Level 12",
            rating = 4.7,
            costForTwo = 1200,
            offer = "Flat 25% OFF on Bill with Gold",
            imageUrl = "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=800&auto=format&fit=crop&q=80"
        ),
        DiningSpot(
            id = "ds_2",
            name = "The Heritage Royal Thali & Haveli",
            cuisines = "Rajasthani, Gujarati, North Indian",
            location = "Dumas Road",
            rating = 4.8,
            costForTwo = 850,
            offer = "Complimentary Welcome Drink + 15% OFF",
            imageUrl = "https://images.unsplash.com/photo-1552566626-52f8b828add9?w=800&auto=format&fit=crop&q=80"
        ),
        DiningSpot(
            id = "ds_3",
            name = "Cafe Botanica & Artisanal Bakery",
            cuisines = "Italian, Specialty Coffee, Woodfired Pizza",
            location = "City Light, Near Lake View",
            rating = 4.6,
            costForTwo = 650,
            offer = "1+1 on Desserts",
            imageUrl = "https://images.unsplash.com/photo-1554118811-1e0d58224f24?w=800&auto=format&fit=crop&q=80"
        )
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E242B))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Celebration,
                            contentDescription = null,
                            tint = Color(0xFFF4A100),
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "ZOMATO DINING OUT",
                            color = Color(0xFFF4A100),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Book tables & pay bills for instant discounts up to 40%",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Section Title
        item {
            Text(
                text = "POPULAR DINING RESTAURANTS",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextSecondary,
                letterSpacing = 1.sp
            )
        }

        // Dining spots
        items(diningSpots) { spot ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        AsyncImage(
                            model = spot.imageUrl,
                            contentDescription = spot.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(70.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                                    )
                                )
                        )
                        if (spot.offer.isNotEmpty()) {
                            PromotionalOfferTag(
                                offerText = spot.offer,
                                style = PromotionalTagStyle.IMAGE_OVERLAY,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(bottom = 8.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = spot.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Surface(
                                color = RatingGreen,
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${spot.rating}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = spot.cuisines,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "${spot.location} • ₹${spot.costForTwo} for two",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {
                                val rest = viewModel.allRestaurants.value.first()
                                onSelectRestaurant(rest)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = ZomatoRed),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Book Table / View Menu", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

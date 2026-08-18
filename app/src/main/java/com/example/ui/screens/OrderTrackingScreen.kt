package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.ui.components.LiveDeliveryMapCanvas
import com.example.ui.components.OrderRatingDialog
import com.example.ui.components.VegNonVegIndicator
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderLight
import com.example.ui.theme.RatingGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VegGreen
import com.example.ui.theme.ZomatoRed
import com.example.ui.theme.ZomatoRedLight
import com.example.viewmodel.AppTab
import com.example.viewmodel.FoodDeliveryViewModel

@Composable
fun OrderTrackingScreen(
    viewModel: FoodDeliveryViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()
    val activeOrder = uiState.activeOrder
    val context = LocalContext.current

    var showCallDialog by remember { mutableStateOf(false) }
    var showChatDialog by remember { mutableStateOf(false) }

    if (activeOrder == null) {
        OrderHistoryScreen(viewModel = viewModel, modifier = modifier)
        return
    }

    val currentStatus = try {
        OrderStatus.valueOf(activeOrder.status)
    } catch (e: Exception) {
        OrderStatus.PLACED
    }

    val progressFraction = when (currentStatus) {
        OrderStatus.PLACED -> 0.05f
        OrderStatus.ACCEPTED -> 0.18f
        OrderStatus.PREPARING -> 0.35f
        OrderStatus.RIDER_ASSIGNED -> 0.50f
        OrderStatus.PICKED_UP -> 0.70f
        OrderStatus.OUT_FOR_DELIVERY -> 0.88f
        OrderStatus.DELIVERED -> 1.0f
        OrderStatus.CANCELLED -> 0.0f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Order Status Header Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = activeOrder.restaurantName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Order #${activeOrder.id}",
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }

                            Surface(
                                color = if (currentStatus == OrderStatus.DELIVERED) RatingGreen else ZomatoRed,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = if (currentStatus == OrderStatus.DELIVERED) "DELIVERED" else "ETA: ${activeOrder.estimatedMinutesRemaining} MINS",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Status banner
                        Surface(
                            color = ZomatoRedLight,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = when (currentStatus) {
                                        OrderStatus.DELIVERED -> Icons.Filled.CheckCircle
                                        OrderStatus.OUT_FOR_DELIVERY, OrderStatus.PICKED_UP -> Icons.Filled.LocalShipping
                                        OrderStatus.PREPARING -> Icons.Filled.Fastfood
                                        else -> Icons.Filled.Restaurant
                                    },
                                    contentDescription = null,
                                    tint = ZomatoRed,
                                    modifier = Modifier.size(24.dp)
                                )
                                Column {
                                    Text(
                                        text = currentStatus.label,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = ZomatoRed
                                    )
                                    Text(
                                        text = currentStatus.description,
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Interactive Animated GPS Map
            item {
                LiveDeliveryMapCanvas(progressFraction = progressFraction)
            }

            // 3. Delivery Partner Info Card & OTP
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(ZomatoRedLight),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = "🛵", fontSize = 22.sp)
                                }

                                Column {
                                    Text(
                                        text = activeOrder.riderName,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(
                                            color = RatingGreen,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${activeOrder.riderRating}",
                                                    fontSize = 10.sp,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(9.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = activeOrder.riderVehicle,
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }

                            // Call & Message buttons
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = { showCallDialog = true },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(Color(0xFFE8F5E9), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Call rider",
                                        tint = RatingGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                IconButton(
                                    onClick = { showChatDialog = true },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .background(ZomatoRedLight, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Chat,
                                        contentDescription = "Message rider",
                                        tint = ZomatoRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Divider(color = BorderLight, modifier = Modifier.padding(vertical = 12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Delivery PIN (OTP)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary
                                )
                                Text(
                                    text = "Share with rider upon delivery",
                                    fontSize = 11.sp,
                                    color = TextSecondary
                                )
                            }

                            Surface(
                                color = Color(0xFFF1F3F5),
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight)
                            ) {
                                Text(
                                    text = activeOrder.otp,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary,
                                    letterSpacing = 4.sp,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Order Stepper Timeline
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ORDER PROGRESS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        val allStages = listOf(
                            OrderStatus.PLACED,
                            OrderStatus.ACCEPTED,
                            OrderStatus.PREPARING,
                            OrderStatus.RIDER_ASSIGNED,
                            OrderStatus.PICKED_UP,
                            OrderStatus.OUT_FOR_DELIVERY,
                            OrderStatus.DELIVERED
                        )

                        allStages.forEachIndexed { index, stage ->
                            val isDone = currentStatus.stepIndex >= stage.stepIndex
                            val isCurrent = currentStatus == stage

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isDone) RatingGreen else Color(0xFFE0E0E0)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isDone) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = stage.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isCurrent) FontWeight.ExtraBold else if (isDone) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isDone) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 5. Items in this Order
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "ITEMS ORDERED",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        activeOrder.items.forEach { itemSnap ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VegNonVegIndicator(isVeg = itemSnap.isVeg, size = 14)
                                    Text(
                                        text = "${itemSnap.quantity}x ${itemSnap.name}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = TextPrimary
                                    )
                                }
                                Text(
                                    text = "₹${(itemSnap.price * itemSnap.quantity).toInt()}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }
                        }

                        Divider(color = BorderLight, modifier = Modifier.padding(vertical = 8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Paid (${activeOrder.paymentMethod})", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Text("₹${activeOrder.grandTotal.toInt()}", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = ZomatoRed)
                        }
                    }
                }
            }

            // 6. Interactive Controls: Simulation advance or rate or cancel
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentStatus == OrderStatus.DELIVERED) {
                        Button(
                            onClick = { viewModel.openRatingModal(activeOrder) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ZomatoRed)
                        ) {
                            Text("Rate Food & Delivery", fontWeight = FontWeight.Bold)
                        }
                    } else if (currentStatus != OrderStatus.CANCELLED) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Simulation button to fast-forward state
                            Button(
                                onClick = { viewModel.manuallyAdvanceOrderStatus() },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF37474F))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("Next Step (Demo)", fontSize = 12.sp)
                                }
                            }

                            OutlinedButton(
                                onClick = { viewModel.cancelOrder(activeOrder.id) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Cancel Order", fontSize = 12.sp, color = ZomatoRed)
                            }
                        }
                    }
                }
            }
        }
    }

    // Call dialog
    if (showCallDialog) {
        AlertDialog(
            onDismissRequest = { showCallDialog = false },
            title = { Text("Calling Delivery Partner", fontWeight = FontWeight.Bold) },
            text = { Text("Connecting masked call to ${activeOrder.riderName} (${activeOrder.riderPhone})...") },
            confirmButton = {
                Button(
                    onClick = {
                        Toast.makeText(context, "Call simulated successfully", Toast.LENGTH_SHORT).show()
                        showCallDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RatingGreen)
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCallDialog = false }) {
                    Text("End Call", color = TextSecondary)
                }
            },
            containerColor = Color.White
        )
    }

    // Chat dialog
    if (showChatDialog) {
        var messageText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showChatDialog = false },
            title = { Text("Message ${activeOrder.riderName}", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("Quick messages:", fontSize = 12.sp, color = TextSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Please ring bell", "Leave at door", "Call when nearby").forEach { quick ->
                            Surface(
                                color = Color(0xFFF1F3F5),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.clickable { messageText = quick }
                            ) {
                                Text(
                                    text = quick,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            Toast.makeText(context, "Message sent to rider: $messageText", Toast.LENGTH_SHORT).show()
                            showChatDialog = false
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Send: \"${messageText.ifEmpty { "Call when near" }}\"")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showChatDialog = false }) {
                    Text("Close")
                }
            },
            containerColor = Color.White
        )
    }

    // Rating modal
    if (uiState.ratingOrderTarget != null) {
        OrderRatingDialog(
            order = uiState.ratingOrderTarget!!,
            onDismiss = { viewModel.dismissRatingModal() },
            onSubmit = { fRate, dRate, fb ->
                viewModel.submitRating(uiState.ratingOrderTarget!!.id, fRate, dRate, fb)
            }
        )
    }
}

@Composable
fun OrderHistoryScreen(
    viewModel: FoodDeliveryViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        if (uiState.orderHistory.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "📦", fontSize = 54.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No past orders yet",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Your food orders will appear here",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.setTab(AppTab.DELIVERY) },
                        colors = ButtonDefaults.buttonColors(containerColor = ZomatoRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Order Food Now")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "PAST ORDERS (${uiState.orderHistory.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )
                }

                items(uiState.orderHistory) { order ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = order.restaurantName,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Order #${order.id}",
                                        fontSize = 12.sp,
                                        color = TextSecondary
                                    )
                                }

                                Surface(
                                    color = if (order.status == OrderStatus.DELIVERED.name) Color(0xFFE8F5E9) else ZomatoRedLight,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = order.status,
                                        color = if (order.status == OrderStatus.DELIVERED.name) RatingGreen else ZomatoRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Divider(color = BorderLight, modifier = Modifier.padding(vertical = 10.dp))

                            order.items.forEach { snap ->
                                Text(
                                    text = "${snap.quantity}x ${snap.name}",
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total: ₹${order.grandTotal.toInt()}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (order.foodRating > 0) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Rated ${order.foodRating.toInt()}★",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFF4A100)
                                            )
                                        }
                                    } else {
                                        TextButton(onClick = { viewModel.openRatingModal(order) }) {
                                            Text("Rate", color = ZomatoRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        }
                                    }

                                    Button(
                                        onClick = { viewModel.reorder(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ZomatoRed),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text("Reorder", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

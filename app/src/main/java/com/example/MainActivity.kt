package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DinnerDining
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Moped
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.DinnerDining
import androidx.compose.material.icons.outlined.Fastfood
import androidx.compose.material.icons.outlined.Moped
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.OrderStatus
import com.example.ui.screens.CartScreen
import com.example.ui.screens.DiningExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RestaurantDetailScreen
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.ZomatoRed
import com.example.ui.theme.ZomatoRedLight
import com.example.viewmodel.AppTab
import com.example.viewmodel.FoodDeliveryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                ZomatoApp()
            }
        }
    }
}

@Composable
fun ZomatoApp(
    viewModel: FoodDeliveryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var isViewingCart by remember { mutableStateOf(false) }

    // Toast listener
    LaunchedEffect(uiState.toastMessage) {
        uiState.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    // Hardware back navigation
    BackHandler(enabled = isViewingCart || uiState.selectedRestaurant != null) {
        if (isViewingCart) {
            isViewingCart = false
        } else if (uiState.selectedRestaurant != null) {
            viewModel.selectRestaurant(null)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (!isViewingCart && uiState.selectedRestaurant == null) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 8.dp,
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .testTag("main_bottom_nav")
                ) {
                    // Delivery Tab
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.DELIVERY,
                        onClick = { viewModel.setTab(AppTab.DELIVERY) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.DELIVERY) Icons.Filled.Fastfood else Icons.Outlined.Fastfood,
                                contentDescription = "Delivery"
                            )
                        },
                        label = {
                            Text(
                                "Delivery",
                                fontWeight = if (uiState.currentTab == AppTab.DELIVERY) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ZomatoRed,
                            selectedTextColor = ZomatoRed,
                            indicatorColor = ZomatoRedLight,
                            unselectedIconColor = Color(0xFF757575),
                            unselectedTextColor = Color(0xFF757575)
                        )
                    )

                    // Dining Tab
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.DINING,
                        onClick = { viewModel.setTab(AppTab.DINING) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.DINING) Icons.Filled.DinnerDining else Icons.Outlined.DinnerDining,
                                contentDescription = "Dining"
                            )
                        },
                        label = {
                            Text(
                                "Dining Out",
                                fontWeight = if (uiState.currentTab == AppTab.DINING) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ZomatoRed,
                            selectedTextColor = ZomatoRed,
                            indicatorColor = ZomatoRedLight,
                            unselectedIconColor = Color(0xFF757575),
                            unselectedTextColor = Color(0xFF757575)
                        )
                    )

                    // Orders Tab
                    val hasActiveOrder = uiState.activeOrder != null &&
                            uiState.activeOrder!!.status != OrderStatus.DELIVERED.name &&
                            uiState.activeOrder!!.status != OrderStatus.CANCELLED.name

                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.ORDERS,
                        onClick = { viewModel.setTab(AppTab.ORDERS) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (hasActiveOrder) {
                                        Badge(containerColor = ZomatoRed) {
                                            Text("1", color = Color.White, fontSize = 9.sp)
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (uiState.currentTab == AppTab.ORDERS) Icons.Filled.Moped else Icons.Outlined.Moped,
                                    contentDescription = "Orders"
                                )
                            }
                        },
                        label = {
                            Text(
                                "Live Orders",
                                fontWeight = if (uiState.currentTab == AppTab.ORDERS) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ZomatoRed,
                            selectedTextColor = ZomatoRed,
                            indicatorColor = ZomatoRedLight,
                            unselectedIconColor = Color(0xFF757575),
                            unselectedTextColor = Color(0xFF757575)
                        )
                    )

                    // Profile Tab
                    NavigationBarItem(
                        selected = uiState.currentTab == AppTab.PROFILE,
                        onClick = { viewModel.setTab(AppTab.PROFILE) },
                        icon = {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = "Profile"
                            )
                        },
                        label = {
                            Text(
                                "Profile",
                                fontWeight = if (uiState.currentTab == AppTab.PROFILE) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 11.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ZomatoRed,
                            selectedTextColor = ZomatoRed,
                            indicatorColor = ZomatoRedLight,
                            unselectedIconColor = Color(0xFF757575),
                            unselectedTextColor = Color(0xFF757575)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundLight)
        ) {
            when {
                isViewingCart -> {
                    CartScreen(
                        viewModel = viewModel,
                        onBack = { isViewingCart = false }
                    )
                }
                uiState.selectedRestaurant != null -> {
                    RestaurantDetailScreen(
                        restaurant = uiState.selectedRestaurant!!,
                        viewModel = viewModel,
                        onBack = { viewModel.selectRestaurant(null) },
                        onNavigateToCart = { isViewingCart = true }
                    )
                }
                else -> {
                    Crossfade(
                        targetState = uiState.currentTab,
                        label = "tab_crossfade"
                    ) { tab ->
                        when (tab) {
                            AppTab.DELIVERY -> {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToCart = { isViewingCart = true },
                                    onNavigateToRestaurant = { rest -> viewModel.selectRestaurant(rest) },
                                    onNavigateToProfile = { viewModel.setTab(AppTab.PROFILE) }
                                )
                            }
                            AppTab.DINING -> {
                                DiningExploreScreen(
                                    viewModel = viewModel,
                                    onSelectRestaurant = { rest -> viewModel.selectRestaurant(rest) }
                                )
                            }
                            AppTab.ORDERS -> {
                                OrderTrackingScreen(
                                    viewModel = viewModel
                                )
                            }
                            AppTab.PROFILE -> {
                                ProfileScreen(
                                    viewModel = viewModel
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

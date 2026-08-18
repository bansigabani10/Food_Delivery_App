package com.example.data

import com.example.model.AddOnOption
import com.example.model.Coupon
import com.example.model.MenuCategory
import com.example.model.MenuItem
import com.example.model.Restaurant
import com.example.model.UserAddress

object SampleData {

    val availableCoupons = listOf(
        Coupon(
            code = "WELCOME50",
            title = "50% OFF up to ₹100",
            discountPercent = 50,
            maxDiscount = 100.0,
            minOrder = 199.0,
            description = "Valid on all restaurants for your hunger cravings!"
        ),
        Coupon(
            code = "FEAST20",
            title = "20% Flat Discount",
            discountPercent = 20,
            maxDiscount = 150.0,
            minOrder = 350.0,
            description = "Get flat 20% off on orders above ₹350"
        ),
        Coupon(
            code = "ZOMATOGOLD",
            title = "Free Delivery + ₹50 OFF",
            discountPercent = 15,
            maxDiscount = 50.0,
            minOrder = 149.0,
            description = "Special Gold VIP offer for fast delivery"
        ),
        Coupon(
            code = "PARTY300",
            title = "₹300 OFF Mega Deal",
            discountPercent = 30,
            maxDiscount = 300.0,
            minOrder = 799.0,
            description = "For group orders and house parties"
        )
    )

    val sampleAddresses = listOf(
        UserAddress(
            id = "addr_1",
            title = "Home",
            addressLine = "Flat 104, Green Heights, Ring Road, Vesu",
            landmark = "Opposite Central Mall",
            isDefault = true
        ),
        UserAddress(
            id = "addr_2",
            title = "Work / Office",
            addressLine = "Floor 4, Tech Innovation Hub, VIP Road",
            landmark = "Near City Square",
            isDefault = false
        ),
        UserAddress(
            id = "addr_3",
            title = "Gym / Club",
            addressLine = "FitZone Sports Arena, Dumas Road",
            landmark = "Behind Palm Meadows",
            isDefault = false
        )
    )

    val cuisineCategories = listOf(
        Pair("Biryani", "🍚"),
        Pair("Pizza", "🍕"),
        Pair("Burgers", "🍔"),
        Pair("North Indian", "🥘"),
        Pair("Chinese", "🍜"),
        Pair("South Indian", "🥞"),
        Pair("Rolls & Wraps", "🌯"),
        Pair("Desserts & Cakes", "🍰"),
        Pair("Momos", "🥟"),
        Pair("Healthy Salads", "🥗"),
        Pair("Ice Creams", "🍨"),
        Pair("Coffee & Chai", "☕")
    )

    val restaurants = listOf(
        Restaurant(
            id = "rest_1",
            name = "Behrouz Biryani - Royal Treats",
            tagline = "Royal Lucknowi & Hyderabadi Dum Biryanis",
            cuisines = listOf("Biryani", "North Indian", "Mughlai", "Kebabs"),
            rating = 4.6,
            ratingCount = "3.8k+",
            deliveryTimeMinutes = 28,
            distanceKm = 2.1,
            costForTwo = 450,
            isVegOnly = false,
            isPromoted = true,
            discountOffer = "60% OFF UPTO ₹120",
            imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=800&auto=format&fit=crop&q=80",
            address = "Shop 12, Royal Plaza, VIP Road",
            menuCategories = listOf(
                MenuCategory(
                    id = "cat_bestsellers",
                    name = "👑 Royal Bestsellers",
                    items = listOf(
                        MenuItem(
                            id = "item_101",
                            name = "Shahi Dum Gosht Biryani (Mutton)",
                            description = "Slow cooked tender mutton dum biryani layered with fragrant long-grain basmati rice and royal spices, served with Gulab Jamun & Mirchi Ka Salan.",
                            price = 449.0,
                            isVeg = false,
                            rating = 4.8,
                            ratingCount = 420,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=600&auto=format&fit=crop&q=80",
                            customAddOns = listOf(
                                AddOnOption("ao_1", "Extra Raita (100ml)", 35.0),
                                AddOnOption("ao_2", "Royal Gulab Jamun (2 pcs)", 59.0),
                                AddOnOption("ao_3", "Double Salan Gravy", 25.0)
                            )
                        ),
                        MenuItem(
                            id = "item_102",
                            name = "Paneer Subz Biryani (Veg Feast)",
                            description = "Marinated cottage cheese cubes and fresh seasonal vegetables layered with saffron scented rice and browned onions.",
                            price = 329.0,
                            isVeg = true,
                            rating = 4.5,
                            ratingCount = 310,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1633945274405-b6c8069047b0?w=600&auto=format&fit=crop&q=80",
                            customAddOns = listOf(
                                AddOnOption("ao_4", "Roasted Papad & Chutney", 20.0),
                                AddOnOption("ao_5", "Boondi Raita", 35.0)
                            )
                        )
                    )
                ),
                MenuCategory(
                    id = "cat_kebabs",
                    name = "🍢 Royal Kebabs & Starters",
                    items = listOf(
                        MenuItem(
                            id = "item_103",
                            name = "Murgh Seekh Kebab (4 Pcs)",
                            description = "Minced chicken skewers infused with green cardamom, mint, and secret royal spice mix.",
                            price = 289.0,
                            isVeg = false,
                            rating = 4.6,
                            ratingCount = 180,
                            imageUrl = "https://images.unsplash.com/photo-1599488615731-7e5c2823ff28?w=600&auto=format&fit=crop&q=80"
                        ),
                        MenuItem(
                            id = "item_104",
                            name = "Dahi Ke Kebab (4 Pcs)",
                            description = "Crispy golden hung curd patties stuffed with crunchy bell peppers and fresh coriander.",
                            price = 239.0,
                            isVeg = true,
                            rating = 4.4,
                            ratingCount = 120,
                            imageUrl = "https://images.unsplash.com/photo-1601050690597-df0568f70950?w=600&auto=format&fit=crop&q=80"
                        )
                    )
                ),
                MenuCategory(
                    id = "cat_desserts",
                    name = "🍮 Sweet Endings",
                    items = listOf(
                        MenuItem(
                            id = "item_105",
                            name = "Kesar Phirni",
                            description = "Traditional Kashmiri saffron and almond infused creamy ground rice pudding.",
                            price = 119.0,
                            isVeg = true,
                            rating = 4.7,
                            ratingCount = 95
                        )
                    )
                )
            )
        ),
        Restaurant(
            id = "rest_2",
            name = "La Milano Pizzeria - Italian Crusts",
            tagline = "Wood-fired artisanal pizzas & cheesy pastas",
            cuisines = listOf("Pizza", "Italian", "Fast Food", "Pastas"),
            rating = 4.4,
            ratingCount = "5.2k+",
            deliveryTimeMinutes = 22,
            distanceKm = 1.6,
            costForTwo = 400,
            isVegOnly = false,
            isPromoted = false,
            discountOffer = "FLAT 40% OFF",
            imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=800&auto=format&fit=crop&q=80",
            address = "Near Central Square, Ring Road",
            menuCategories = listOf(
                MenuCategory(
                    id = "cat_pizza_fav",
                    name = "🍕 Signature Hand-Tossed Pizzas",
                    items = listOf(
                        MenuItem(
                            id = "item_201",
                            name = "7 Cheese Overload Pizza (Medium)",
                            description = "Mozzarella, Cheddar, Gouda, Parmesan, Monterey Jack, Ricotta & Feta with garlic herb glaze.",
                            price = 379.0,
                            isVeg = true,
                            rating = 4.7,
                            ratingCount = 540,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1574071318508-1cdbab80d002?w=600&auto=format&fit=crop&q=80",
                            customAddOns = listOf(
                                AddOnOption("ao_p1", "Cheese Burst Crust", 75.0),
                                AddOnOption("ao_p2", "Extra Jalapenos & Olives", 45.0),
                                AddOnOption("ao_p3", "Cheesy Dip", 30.0)
                            )
                        ),
                        MenuItem(
                            id = "item_202",
                            name = "Peri-Peri Smoked Chicken Pizza",
                            description = "Fiery peri-peri chicken chunks, sliced red paprika, capsicum, crunchy onion & mozzarella.",
                            price = 429.0,
                            isVeg = false,
                            rating = 4.6,
                            ratingCount = 380,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=600&auto=format&fit=crop&q=80",
                            customAddOns = listOf(
                                AddOnOption("ao_p1", "Cheese Burst Crust", 75.0),
                                AddOnOption("ao_p4", "Extra Smoked Chicken", 60.0)
                            )
                        )
                    )
                ),
                MenuCategory(
                    id = "cat_sides",
                    name = "🥖 Garlic Breads & Pastas",
                    items = listOf(
                        MenuItem(
                            id = "item_203",
                            name = "Stuffed Garlic Breadsticks",
                            description = "Freshly baked garlic bread filled with molten cheese, sweet corn, and jalapeno slices.",
                            price = 159.0,
                            isVeg = true,
                            rating = 4.5,
                            ratingCount = 290,
                            imageUrl = "https://images.unsplash.com/photo-1619895092538-128341789043?w=600&auto=format&fit=crop&q=80"
                        ),
                        MenuItem(
                            id = "item_204",
                            name = "Creamy Alfredo White Sauce Pasta",
                            description = "Penne in rich parmesan cream sauce with sauteed broccoli, mushroom and oregano.",
                            price = 249.0,
                            isVeg = true,
                            rating = 4.3,
                            ratingCount = 140
                        )
                    )
                )
            )
        ),
        Restaurant(
            id = "rest_3",
            name = "Kailash Parbat - Pure Veg Legacy",
            tagline = "Authentic Sindhi & North Indian Delicacies",
            cuisines = listOf("North Indian", "Street Food", "Chaat", "Thali"),
            rating = 4.5,
            ratingCount = "4.1k+",
            deliveryTimeMinutes = 30,
            distanceKm = 3.2,
            costForTwo = 500,
            isVegOnly = true,
            isPromoted = true,
            discountOffer = "50% OFF UPTO ₹100",
            imageUrl = "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=800&auto=format&fit=crop&q=80",
            address = "G-4, Silver Arcade, Parle Point",
            menuCategories = listOf(
                MenuCategory(
                    id = "cat_thali",
                    name = "🍛 Executive Thalis & Combos",
                    items = listOf(
                        MenuItem(
                            id = "item_301",
                            name = "Royal KP Special Maharaja Thali",
                            description = "Paneer Butter Masala, Dal Makhani, Mix Veg, Jeera Rice, 2 Butter Naan, Gulab Jamun, Salad & Raita.",
                            price = 369.0,
                            isVeg = true,
                            rating = 4.8,
                            ratingCount = 680,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1626777552726-4a6b54c97e46?w=600&auto=format&fit=crop&q=80",
                            customAddOns = listOf(
                                AddOnOption("ao_th1", "Extra Butter Naan (1 pc)", 45.0),
                                AddOnOption("ao_th2", "Sweet Lassi Glass", 65.0)
                            )
                        ),
                        MenuItem(
                            id = "item_302",
                            name = "Dal Makhani with Chur Chur Naan",
                            description = "Slow simmered black lentils cooked overnight with cream & butter, served with crisp crushed naan.",
                            price = 269.0,
                            isVeg = true,
                            rating = 4.6,
                            ratingCount = 310,
                            isBestseller = true
                        )
                    )
                ),
                MenuCategory(
                    id = "cat_chaat",
                    name = "🍢 Delhi Famous Chaat",
                    items = listOf(
                        MenuItem(
                            id = "item_303",
                            name = "KP Special Dahi Puri (6 pcs)",
                            description = "Crisp puris loaded with spiced potatoes, chilled sweet curd, tangy tamarind and spicy mint chutneys.",
                            price = 139.0,
                            isVeg = true,
                            rating = 4.9,
                            ratingCount = 490
                        ),
                        MenuItem(
                            id = "item_304",
                            name = "Chole Bhature (2 Giant Bhature)",
                            description = "Spicy Punjabi chole served with fluffy hot bhature, pickled onions, and fried green chilli.",
                            price = 199.0,
                            isVeg = true,
                            rating = 4.7,
                            ratingCount = 420
                        )
                    )
                )
            )
        ),
        Restaurant(
            id = "rest_4",
            name = "Burger King - Flame Grilled",
            tagline = "Taste Is King. Flame grilled goodness",
            cuisines = listOf("Burgers", "Fast Food", "Beverages", "Fries"),
            rating = 4.3,
            ratingCount = "8.9k+",
            deliveryTimeMinutes = 18,
            distanceKm = 1.2,
            costForTwo = 300,
            isVegOnly = false,
            isPromoted = false,
            discountOffer = "FREE DELIVERY",
            imageUrl = "https://images.unsplash.com/photo-1571091718767-18b5b1457add?w=800&auto=format&fit=crop&q=80",
            address = "Nexus Mall, Ground Floor",
            menuCategories = listOf(
                MenuCategory(
                    id = "cat_whoppers",
                    name = "🍔 Flame-Grilled Whoppers",
                    items = listOf(
                        MenuItem(
                            id = "item_401",
                            name = "Veg Whopper with Cheese + Fries Meal",
                            description = "Signature flame grilled crispy patty with crunchy lettuce, ripe tomatoes, pickles, creamy mayo and melted cheese.",
                            price = 239.0,
                            isVeg = true,
                            rating = 4.5,
                            ratingCount = 740,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1550547660-d9450f859349?w=600&auto=format&fit=crop&q=80",
                            customAddOns = listOf(
                                AddOnOption("ao_bk1", "Upgrade to King Peri-Peri Fries", 39.0),
                                AddOnOption("ao_bk2", "Add Extra Cheese Slice", 25.0),
                                AddOnOption("ao_bk3", "Chilled Coke (Large)", 50.0)
                            )
                        ),
                        MenuItem(
                            id = "item_402",
                            name = "Chicken Whopper Double Patty Meal",
                            description = "Double flame-grilled chicken patties, creamy mayo, fresh lettuce, and sesame toasted buns.",
                            price = 319.0,
                            isVeg = false,
                            rating = 4.6,
                            ratingCount = 610,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=600&auto=format&fit=crop&q=80"
                        )
                    )
                ),
                MenuCategory(
                    id = "cat_sides_bk",
                    name = "🍟 Crispy Sides & Shakes",
                    items = listOf(
                        MenuItem(
                            id = "item_403",
                            name = "Peri-Peri Crispy Chicken Wings (4 pcs)",
                            description = "Juicy fried chicken wings tossed in zesty peri-peri seasoning.",
                            price = 189.0,
                            isVeg = false,
                            rating = 4.4,
                            ratingCount = 220
                        ),
                        MenuItem(
                            id = "item_404",
                            name = "Thick Belgian Chocolate Shake",
                            description = "Rich velvety chocolate shake topped with whipped chocolate drizzle.",
                            price = 149.0,
                            isVeg = true,
                            rating = 4.7,
                            ratingCount = 310
                        )
                    )
                )
            )
        ),
        Restaurant(
            id = "rest_5",
            name = "Wok Express & Momos - Pan Asian",
            tagline = "Hot Sizzling Noodles, Rice Bowls & Dimsums",
            cuisines = listOf("Chinese", "Asian", "Momos", "Noodles"),
            rating = 4.4,
            ratingCount = "2.7k+",
            deliveryTimeMinutes = 26,
            distanceKm = 2.8,
            costForTwo = 380,
            isVegOnly = false,
            isPromoted = false,
            discountOffer = "30% OFF ON ALL BOWLS",
            imageUrl = "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=800&auto=format&fit=crop&q=80",
            address = "Food Street, City Light Road",
            menuCategories = listOf(
                MenuCategory(
                    id = "cat_momos",
                    name = "🥟 Steamed & Kurkure Momos",
                    items = listOf(
                        MenuItem(
                            id = "item_501",
                            name = "Kurkure Paneer Momos (6 pcs)",
                            description = "Crunchy coated fried momos packed with spiced paneer, served with spicy schezwan dip & mayo.",
                            price = 179.0,
                            isVeg = true,
                            rating = 4.8,
                            ratingCount = 520,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1534422298391-e4f8c172dddb?w=600&auto=format&fit=crop&q=80"
                        ),
                        MenuItem(
                            id = "item_502",
                            name = "Schezwan Chicken Hakka Noodles",
                            description = "Wok tossed noodles with shredded chicken, crunchy peppers, cabbage and spicy schezwan sauce.",
                            price = 229.0,
                            isVeg = false,
                            rating = 4.5,
                            ratingCount = 280,
                            isBestseller = true
                        )
                    )
                )
            )
        ),
        Restaurant(
            id = "rest_6",
            name = "Sweet Truth & Belgian Waffle Co",
            tagline = "Warm crispy waffles, brownies & decadent cakes",
            cuisines = listOf("Desserts & Cakes", "Ice Creams", "Bakery"),
            rating = 4.7,
            ratingCount = "3.4k+",
            deliveryTimeMinutes = 15,
            distanceKm = 1.0,
            costForTwo = 250,
            isVegOnly = true,
            isPromoted = true,
            discountOffer = "BUY 1 GET 1 ON WAFFLES",
            imageUrl = "https://images.unsplash.com/photo-1565958011703-44f9829ba187?w=800&auto=format&fit=crop&q=80",
            address = "Shop 5, Lake View Garden, Vesu",
            menuCategories = listOf(
                MenuCategory(
                    id = "cat_waffles",
                    name = "🧇 Fresh Belgian Waffles",
                    items = listOf(
                        MenuItem(
                            id = "item_601",
                            name = "Triple Chocolate Loaded Waffle",
                            description = "Crispy warm vanilla waffle smothered with molten dark, milk and white Belgian chocolate.",
                            price = 169.0,
                            isVeg = true,
                            rating = 4.9,
                            ratingCount = 890,
                            isBestseller = true,
                            imageUrl = "https://images.unsplash.com/photo-1562376552-0d160a2f238d?w=600&auto=format&fit=crop&q=80"
                        ),
                        MenuItem(
                            id = "item_602",
                            name = "Nutella & Roasted Almond Waffle",
                            description = "Generous spread of hazelnut Nutella topped with toasted almond flakes.",
                            price = 189.0,
                            isVeg = true,
                            rating = 4.8,
                            ratingCount = 610,
                            isBestseller = true
                        )
                    )
                )
            )
        )
    )
}

package com.example.data

import android.util.Log
import com.example.model.CartItemSnapshot
import com.example.model.Order
import com.example.model.OrderStatus
import com.example.model.UserAddress
import com.example.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val firestore: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (e: Exception) {
        Log.w("FirestoreRepository", "Firestore init warning: ${e.message}")
        null
    }

    suspend fun saveOrder(order: Order): Boolean {
        if (firestore == null) return true
        return try {
            val orderMap = hashMapOf(
                "id" to order.id,
                "userId" to order.userId,
                "userName" to order.userName,
                "userEmail" to order.userEmail,
                "restaurantId" to order.restaurantId,
                "restaurantName" to order.restaurantName,
                "itemTotal" to order.itemTotal,
                "deliveryFee" to order.deliveryFee,
                "platformFee" to order.platformFee,
                "taxes" to order.taxes,
                "discount" to order.discount,
                "tip" to order.tip,
                "grandTotal" to order.grandTotal,
                "paymentMethod" to order.paymentMethod,
                "deliveryAddress" to order.deliveryAddress,
                "deliveryInstructions" to order.deliveryInstructions,
                "contactless" to order.contactless,
                "status" to order.status,
                "createdAt" to order.createdAt,
                "estimatedMinutesRemaining" to order.estimatedMinutesRemaining,
                "riderName" to order.riderName,
                "riderPhone" to order.riderPhone,
                "riderVehicle" to order.riderVehicle,
                "riderRating" to order.riderRating,
                "otp" to order.otp,
                "foodRating" to order.foodRating,
                "deliveryRating" to order.deliveryRating,
                "reviewFeedback" to order.reviewFeedback,
                "items" to order.items.map {
                    hashMapOf(
                        "id" to it.id,
                        "name" to it.name,
                        "price" to it.price,
                        "quantity" to it.quantity,
                        "isVeg" to it.isVeg,
                        "addOnsSummary" to it.addOnsSummary
                    )
                }
            )

            // Save in user's order subcollection
            val userRef = if (order.userId.isNotEmpty()) {
                firestore.collection("users").document(order.userId).collection("orders").document(order.id)
            } else null

            userRef?.set(orderMap)?.await()
            // Also save in global orders collection
            firestore.collection("orders").document(order.id).set(orderMap).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to save order in Firestore: ${e.message}")
            false
        }
    }

    suspend fun updateOrderRating(orderId: String, userId: String, foodRating: Float, deliveryRating: Float, feedback: String): Boolean {
        if (firestore == null) return true
        return try {
            val updates = mapOf(
                "foodRating" to foodRating,
                "deliveryRating" to deliveryRating,
                "reviewFeedback" to feedback
            )
            if (userId.isNotEmpty()) {
                firestore.collection("users").document(userId).collection("orders").document(orderId).update(updates).await()
            }
            firestore.collection("orders").document(orderId).update(updates).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to update order rating: ${e.message}")
            false
        }
    }

    fun getOrdersFlow(userId: String): Flow<List<Order>> = callbackFlow {
        if (firestore == null || userId.isEmpty()) {
            trySend(emptyList())
            awaitClose {}
            return@callbackFlow
        }

        val listener = firestore.collection("users")
            .document(userId)
            .collection("orders")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("FirestoreRepository", "Listen failed: $error")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        try {
                            val itemsRaw = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
                            val items = itemsRaw.map { m ->
                                CartItemSnapshot(
                                    id = m["id"] as? String ?: "",
                                    name = m["name"] as? String ?: "",
                                    price = (m["price"] as? Number)?.toDouble() ?: 0.0,
                                    quantity = (m["quantity"] as? Number)?.toInt() ?: 1,
                                    isVeg = m["isVeg"] as? Boolean ?: true,
                                    addOnsSummary = m["addOnsSummary"] as? String ?: ""
                                )
                            }
                            Order(
                                id = doc.getString("id") ?: doc.id,
                                userId = doc.getString("userId") ?: userId,
                                userName = doc.getString("userName") ?: "",
                                userEmail = doc.getString("userEmail") ?: "",
                                restaurantId = doc.getString("restaurantId") ?: "",
                                restaurantName = doc.getString("restaurantName") ?: "",
                                items = items,
                                itemTotal = doc.getDouble("itemTotal") ?: 0.0,
                                deliveryFee = doc.getDouble("deliveryFee") ?: 0.0,
                                platformFee = doc.getDouble("platformFee") ?: 5.0,
                                taxes = doc.getDouble("taxes") ?: 0.0,
                                discount = doc.getDouble("discount") ?: 0.0,
                                tip = doc.getDouble("tip") ?: 0.0,
                                grandTotal = doc.getDouble("grandTotal") ?: 0.0,
                                paymentMethod = doc.getString("paymentMethod") ?: "UPI",
                                deliveryAddress = doc.getString("deliveryAddress") ?: "",
                                deliveryInstructions = doc.getString("deliveryInstructions") ?: "",
                                contactless = doc.getBoolean("contactless") ?: false,
                                status = doc.getString("status") ?: OrderStatus.PLACED.name,
                                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                                estimatedMinutesRemaining = (doc.getLong("estimatedMinutesRemaining") ?: 20).toInt(),
                                riderName = doc.getString("riderName") ?: "Ramesh Kumar",
                                riderPhone = doc.getString("riderPhone") ?: "+91 98765 43210",
                                riderVehicle = doc.getString("riderVehicle") ?: "Honda Activa",
                                riderRating = doc.getDouble("riderRating") ?: 4.9,
                                otp = doc.getString("otp") ?: "4921",
                                foodRating = (doc.getDouble("foodRating") ?: 0.0).toFloat(),
                                deliveryRating = (doc.getDouble("deliveryRating") ?: 0.0).toFloat(),
                                reviewFeedback = doc.getString("reviewFeedback") ?: ""
                            )
                        } catch (ex: Exception) {
                            Log.e("FirestoreRepository", "Parsing order error: ${ex.message}")
                            null
                        }
                    }
                    trySend(list)
                }
            }
        awaitClose { listener.remove() }
    }

    suspend fun saveUserProfile(profile: UserProfile): Boolean {
        if (firestore == null || profile.uid.isEmpty()) return true
        return try {
            val userMap = hashMapOf(
                "uid" to profile.uid,
                "email" to profile.email,
                "displayName" to profile.displayName,
                "photoUrl" to profile.photoUrl,
                "phone" to profile.phone,
                "addresses" to profile.savedAddresses.map {
                    hashMapOf(
                        "id" to it.id,
                        "title" to it.title,
                        "addressLine" to it.addressLine,
                        "landmark" to it.landmark,
                        "isDefault" to it.isDefault
                    )
                }
            )
            firestore.collection("users").document(profile.uid).set(userMap).await()
            true
        } catch (e: Exception) {
            Log.e("FirestoreRepository", "Failed to save profile: ${e.message}")
            false
        }
    }
}

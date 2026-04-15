package com.example.fashionclick.viewmodel

import androidx.lifecycle.ViewModel
import com.example.fashionclick.model.Address
import com.example.fashionclick.model.AppNotification
import com.example.fashionclick.model.Order
import com.example.fashionclick.model.PaymentMethod
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val userId get() = auth.currentUser?.uid

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _addresses = MutableStateFlow<List<Address>>(emptyList())
    val addresses: StateFlow<List<Address>> = _addresses.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    private val _paymentMethods = MutableStateFlow<List<PaymentMethod>>(emptyList())
    val paymentMethods: StateFlow<List<PaymentMethod>> = _paymentMethods.asStateFlow()

    private val _wishlistCount = MutableStateFlow(0)
    val wishlistCount: StateFlow<Int> = _wishlistCount.asStateFlow()

    private var ordersListener: ListenerRegistration? = null
    private var addressListener: ListenerRegistration? = null
    private var notifListener: ListenerRegistration? = null
    private var wishlistListener: ListenerRegistration? = null
    private var paymentListener: ListenerRegistration? = null

    init {
        startListeners()
    }

    private fun startListeners() {
        val uid = userId ?: return
        val userRef = firestore.collection("users").document(uid)

        // Real-time orders (sorted newest first)
        ordersListener?.remove()
        ordersListener = userRef.collection("orders")
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    _orders.value = snap.toObjects(Order::class.java)
                        .sortedByDescending { it.orderDate }
                }
            }

        // Real-time addresses
        addressListener?.remove()
        addressListener = userRef.collection("addresses")
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    _addresses.value = snap.toObjects(Address::class.java)
                }
            }

        // Real-time notifications (sorted newest first)
        notifListener?.remove()
        notifListener = userRef.collection("notifications")
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    _notifications.value = snap.toObjects(AppNotification::class.java)
                        .sortedByDescending { it.timestamp }
                }
            }

        // Real-time wishlist count
        wishlistListener?.remove()
        wishlistListener = userRef.collection("wishlist")
            .addSnapshotListener { snap, _ ->
                _wishlistCount.value = snap?.size() ?: 0
            }

        // Real-time payment methods
        paymentListener?.remove()
        paymentListener = userRef.collection("payment_methods")
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    _paymentMethods.value = snap.toObjects(PaymentMethod::class.java)
                }
            }
    }

    override fun onCleared() {
        super.onCleared()
        ordersListener?.remove()
        addressListener?.remove()
        notifListener?.remove()
        wishlistListener?.remove()
        paymentListener?.remove()
    }

    // ── Address Operations ─────────────────────────────────────────────
    fun addAddress(address: Address) {
        val uid = userId ?: return
        val docRef = firestore.collection("users").document(uid).collection("addresses").document()
        val newAddress = address.copy(id = docRef.id)

        if (newAddress.isDefault) {
            clearDefaultAddress(uid) {
                docRef.set(newAddress)
            }
        } else {
            docRef.set(newAddress)
        }
    }

    fun deleteAddress(addressId: String) {
        val uid = userId ?: return
        firestore.collection("users").document(uid).collection("addresses").document(addressId).delete()
    }

    fun setDefaultAddress(addressId: String) {
        val uid = userId ?: return
        clearDefaultAddress(uid) {
            firestore.collection("users").document(uid).collection("addresses").document(addressId)
                .update("isDefault", true)
        }
    }

    private fun clearDefaultAddress(uid: String, onComplete: () -> Unit) {
        firestore.collection("users").document(uid).collection("addresses")
            .whereEqualTo("isDefault", true)
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = firestore.batch()
                for (doc in snapshot.documents) {
                    batch.update(doc.reference, "isDefault", false)
                }
                batch.commit().addOnCompleteListener {
                    onComplete()
                }
            }
            .addOnFailureListener {
                onComplete()
            }
    }

    // ── Payment Method Operations ──────────────────────────────────────
    fun addPaymentMethod(paymentMethod: PaymentMethod) {
        val uid = userId ?: return
        val docRef = firestore.collection("users").document(uid).collection("payment_methods").document()
        val newPayment = paymentMethod.copy(id = docRef.id)

        if (newPayment.isDefault) {
            clearDefaultPaymentMethod(uid) {
                docRef.set(newPayment)
            }
        } else {
            docRef.set(newPayment)
        }
    }

    fun deletePaymentMethod(paymentId: String) {
        val uid = userId ?: return
        firestore.collection("users").document(uid).collection("payment_methods").document(paymentId).delete()
    }

    private fun clearDefaultPaymentMethod(uid: String, onComplete: () -> Unit) {
        firestore.collection("users").document(uid).collection("payment_methods")
            .whereEqualTo("isDefault", true)
            .get()
            .addOnSuccessListener { snapshot ->
                val batch = firestore.batch()
                for (doc in snapshot.documents) {
                    batch.update(doc.reference, "isDefault", false)
                }
                batch.commit().addOnCompleteListener { onComplete() }
            }
            .addOnFailureListener { onComplete() }
    }
}

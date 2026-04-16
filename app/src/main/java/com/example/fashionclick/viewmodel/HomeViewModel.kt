package com.example.fashionclick.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fashionclick.model.*
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class HomeViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    private var cartListener: com.google.firebase.firestore.ListenerRegistration? = null

    private val _banners = MutableStateFlow<List<Banner>>(emptyList())
    val banners: StateFlow<List<Banner>> = _banners.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    private val _featuredProducts = MutableStateFlow<List<Product>>(emptyList())
    val featuredProducts: StateFlow<List<Product>> = _featuredProducts.asStateFlow()

    private val _trendingProducts = MutableStateFlow<List<Product>>(emptyList())
    val trendingProducts: StateFlow<List<Product>> = _trendingProducts.asStateFlow()

    private val _popularBrands = MutableStateFlow<List<Brand>>(emptyList())
    val popularBrands: StateFlow<List<Brand>> = _popularBrands.asStateFlow()

    private val _allProducts = MutableStateFlow<List<Product>>(emptyList())
    val allProducts: StateFlow<List<Product>> = _allProducts.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _wishlistItems = MutableStateFlow<List<Product>>(emptyList())
    val wishlistItems: StateFlow<List<Product>> = _wishlistItems.asStateFlow()

    private var wishlistListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var addressListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var ordersListener: com.google.firebase.firestore.ListenerRegistration? = null
    private var notifListener: com.google.firebase.firestore.ListenerRegistration? = null

    private val _addresses = MutableStateFlow<List<Address>>(emptyList())
    val addresses: StateFlow<List<Address>> = _addresses.asStateFlow()

    private val _orders = MutableStateFlow<List<Order>>(emptyList())
    val orders: StateFlow<List<Order>> = _orders.asStateFlow()

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    init {
        fetchData()
        observeCart()
        observeWishlist()
        observeAddresses()
        observeOrders()
        seedNotificationsIfEmpty()
    }

    fun observeCart() {
        val uid = auth.currentUser?.uid ?: return
        cartListener?.remove()
        cartListener = firestore.collection("users").document(uid).collection("cart")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    android.util.Log.e("HomeViewModel", "Cart listener error: ${e.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    _cartItems.value = snapshot.toObjects(CartItem::class.java)
                }
            }
    }

    fun observeWishlist() {
        val uid = auth.currentUser?.uid ?: return
        wishlistListener?.remove()
        wishlistListener = firestore.collection("users").document(uid).collection("wishlist")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    android.util.Log.e("HomeViewModel", "Wishlist listener error: ${e.message}")
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    _wishlistItems.value = snapshot.toObjects(Product::class.java)
                }
            }
    }

    fun fetchData() {
        viewModelScope.launch {
            _isLoading.value = true

            try {
                val snapshot = firestore.collection("products").get().await()
                val brandSnapshot = firestore.collection("brands").get().await()
                val existingLogoUrl = brandSnapshot.documents.firstOrNull()?.getString("logoUrl") ?: ""

                // Re-seed only if: DB is empty, or has old wikimedia/svg logos
                val needsReseed = snapshot.isEmpty
                    || existingLogoUrl.contains("wikimedia")
                    || existingLogoUrl.contains(".svg")

                if (needsReseed) {
                    // clearAndSeedDatabase is a suspend function — await it fully before fetching
                    var seedSuccess = false
                    com.example.fashionclick.utils.MockDataSeeder.clearAndSeedDatabase { success ->
                        seedSuccess = success
                    }
                    // After seeder callback completes, fetch fresh data
                    fetchFromFirebaseAfterSeed()
                } else {
                    fetchFromFirebaseAfterSeed()
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error fetching data: ${e.message}", e)
                _isLoading.value = false
            }
        }
    }

    
    private fun fetchFromFirebaseAfterSeed() {
        viewModelScope.launch {
            try {
                val bannersTask = firestore.collection("banners").get().await()
                _banners.value = bannersTask.toObjects(Banner::class.java)

                val categoriesTask = firestore.collection("categories").get().await()
                _categories.value = categoriesTask.toObjects(Category::class.java)

                val productsTask = firestore.collection("products").get().await()
                val allProducts = productsTask.toObjects(Product::class.java)
                _allProducts.value = allProducts
                // Split: top-discounted = featured section, rest = trending
                val sortedByDiscount = allProducts.sortedByDescending { it.discountPercentage }
                _featuredProducts.value = sortedByDiscount.take(6)   // top 6 discounted as featured
                _trendingProducts.value = sortedByDiscount.drop(6)   // rest as trending

                val brandsTask = firestore.collection("brands").get().await()
                _popularBrands.value = brandsTask.toObjects(Brand::class.java)

            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- Cart Management ---

    fun addToCart(product: Product, quantity: Int = 1, size: String, colorHex: String) {
        val uid = auth.currentUser?.uid ?: return
        val cartId = "${product.id}_${size}_${colorHex.replace("#", "")}"
        
        viewModelScope.launch {
            try {
                val docRef = firestore.collection("users").document(uid).collection("cart").document(cartId)
                val snapshot = docRef.get().await()
                
                if (snapshot.exists()) {
                    val existingQty = snapshot.getLong("quantity") ?: 0L
                    docRef.update("quantity", existingQty + quantity).await()
                } else {
                    val newItem = CartItem(product, quantity, size, colorHex)
                    docRef.set(newItem).await()
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error adding to cart: ${e.message}")
            }
        }
    }

    fun incrementQuantity(productId: String, size: String, colorHex: String) {
        val uid = auth.currentUser?.uid ?: return
        val cartId = "${productId}_${size}_${colorHex.replace("#", "")}"
        
        viewModelScope.launch {
            try {
                val docRef = firestore.collection("users").document(uid).collection("cart").document(cartId)
                val snapshot = docRef.get().await()
                if (snapshot.exists()) {
                    val existingQty = snapshot.getLong("quantity") ?: 0L
                    docRef.update("quantity", existingQty + 1).await()
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error incrementing: ${e.message}")
            }
        }
    }

    fun decrementQuantity(productId: String, size: String, colorHex: String) {
        val uid = auth.currentUser?.uid ?: return
        val cartId = "${productId}_${size}_${colorHex.replace("#", "")}"
        
        viewModelScope.launch {
            try {
                val docRef = firestore.collection("users").document(uid).collection("cart").document(cartId)
                val snapshot = docRef.get().await()
                if (snapshot.exists()) {
                    val existingQty = snapshot.getLong("quantity") ?: 1L
                    if (existingQty > 1) {
                        docRef.update("quantity", existingQty - 1).await()
                    } else {
                        // Optional: remove if qty becomes 0?
                        // For now just keep at 1 as per current logic
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error decrementing: ${e.message}")
            }
        }
    }

    fun removeFromCart(productId: String, size: String, colorHex: String) {
        val uid = auth.currentUser?.uid ?: return
        val cartId = "${productId}_${size}_${colorHex.replace("#", "")}"
        
        viewModelScope.launch {
            try {
                firestore.collection("users").document(uid).collection("cart")
                    .document(cartId).delete().await()
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error removing from cart: ${e.message}")
            }
        }
    }

    fun clearUserData() {
        _cartItems.value = emptyList()
        _wishlistItems.value = emptyList()
        _addresses.value = emptyList()
        _orders.value = emptyList()
        _notifications.value = emptyList()
        cartListener?.remove(); cartListener = null
        wishlistListener?.remove(); wishlistListener = null
        addressListener?.remove(); addressListener = null
        ordersListener?.remove(); ordersListener = null
        notifListener?.remove(); notifListener = null
    }

    // ── Address CRUD ──────────────────────────────────────────────

    fun observeAddresses() {
        val uid = auth.currentUser?.uid ?: return
        addressListener?.remove()
        addressListener = firestore.collection("users").document(uid).collection("addresses")
            .addSnapshotListener { snap, _ ->
                if (snap != null) _addresses.value = snap.toObjects(Address::class.java)
            }
    }

    fun addAddress(address: Address, onResult: (Boolean) -> Unit = {}) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val ref = firestore.collection("users").document(uid).collection("addresses").document()
                val newAddr = address.copy(id = ref.id)
                // If this is first address or marked default, clear other defaults first
                if (newAddr.isDefault) {
                    _addresses.value.forEach { existing ->
                        if (existing.isDefault) {
                            firestore.collection("users").document(uid)
                                .collection("addresses").document(existing.id)
                                .update("isDefault", false).await()
                        }
                    }
                }
                ref.set(newAddr).await()
                onResult(true)
            } catch (e: Exception) { onResult(false) }
        }
    }

    fun deleteAddress(addressId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                firestore.collection("users").document(uid).collection("addresses")
                    .document(addressId).delete().await()
            } catch (e: Exception) { android.util.Log.e("HVM", "deleteAddress: ${e.message}") }
        }
    }

    fun setDefaultAddress(addressId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val batch = firestore.batch()
                _addresses.value.forEach { addr ->
                    val ref = firestore.collection("users").document(uid)
                        .collection("addresses").document(addr.id)
                    batch.update(ref, "isDefault", addr.id == addressId)
                }
                batch.commit().await()
            } catch (e: Exception) { android.util.Log.e("HVM", "setDefault: ${e.message}") }
        }
    }

    // ── Orders ───────────────────────────────────────────────────

    fun observeOrders() {
        val uid = auth.currentUser?.uid ?: return
        ordersListener?.remove()
        ordersListener = firestore.collection("users").document(uid).collection("orders")
            .addSnapshotListener { snap, _ ->
                if (snap != null) {
                    val raw = snap.toObjects(Order::class.java)
                    _orders.value = raw.sortedByDescending { it.orderDate }
                }
            }
    }

    fun placeOrder(cartItems: List<CartItem>, address: Address?, onResult: (Boolean) -> Unit = {}) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val orderProducts = cartItems.map { ci ->
                    OrderProduct(
                        productId = ci.product.id,
                        title = ci.product.title,
                        imageUrl = ci.product.imageUrl,
                        brand = ci.product.brand,
                        finalPrice = ci.product.finalPrice,
                        quantity = ci.quantity,
                        size = ci.size,
                        colorHex = ci.colorHex
                    )
                }
                val total = cartItems.sumOf { it.product.finalPrice * it.quantity }
                val ref = firestore.collection("users").document(uid).collection("orders").document()
                val order = Order(
                    id = ref.id,
                    products = orderProducts,
                    total = total,
                    status = "Processing",
                    orderDate = System.currentTimeMillis(),
                    deliveryAddress = address?.let { "${it.addressLine1}, ${it.city}, ${it.state} - ${it.pincode}" } ?: ""
                )
                ref.set(order).await()
                // Clear cart after order
                cartItems.forEach { ci ->
                    val cartId = "${ci.product.id}_${ci.size}_${ci.colorHex.replace("#", "")}"
                    firestore.collection("users").document(uid).collection("cart")
                        .document(cartId).delete().await()
                }
                onResult(true)
            } catch (e: Exception) { onResult(false) }
        }
    }

    // ── Notifications ─────────────────────────────────────────────

    private fun seedNotificationsIfEmpty() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                val snap = firestore.collection("users").document(uid).collection("notifications").get().await()
                if (snap.isEmpty) {
                    val defaults = listOf(
                        AppNotification(id = "n1", title = "Welcome to FashionClick! 🎉", body = "Explore thousands of products from top brands.", type = "system", timestamp = System.currentTimeMillis() - 86400000L),
                        AppNotification(id = "n2", title = "Exclusive Offer", body = "Get 20% off on your first order. Use code FIRST20.", type = "offer", timestamp = System.currentTimeMillis() - 3600000L),
                        AppNotification(id = "n3", title = "New Arrivals", body = "Check out the latest summer collection from Zara & H&M.", type = "offer", timestamp = System.currentTimeMillis())
                    )
                    defaults.forEach { notif ->
                        firestore.collection("users").document(uid).collection("notifications")
                            .document(notif.id).set(notif).await()
                    }
                }
                notifListener?.remove()
                notifListener = firestore.collection("users").document(uid).collection("notifications")
                    .addSnapshotListener { snap2, _ ->
                        if (snap2 != null) {
                            val list = snap2.toObjects(AppNotification::class.java)
                            _notifications.value = list.sortedByDescending { it.timestamp }
                        }
                    }
            } catch (e: Exception) { android.util.Log.e("HVM", "seedNotif: ${e.message}") }
        }
    }

    fun markNotificationRead(notifId: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                firestore.collection("users").document(uid).collection("notifications")
                    .document(notifId).update("isRead", true).await()
            } catch (e: Exception) { android.util.Log.e("HVM", "markRead: ${e.message}") }
        }
    }

    // --- Wishlist Management ---

    fun toggleWishlist(product: Product) {
        val uid = auth.currentUser?.uid ?: return
        val docRef = firestore.collection("users").document(uid).collection("wishlist").document(product.id)
        
        viewModelScope.launch {
            try {
                val snapshot = docRef.get().await()
                if (snapshot.exists()) {
                    docRef.delete().await()
                } else {
                    docRef.set(product).await()
                }
            } catch (e: Exception) {
                android.util.Log.e("HomeViewModel", "Error toggling wishlist: ${e.message}")
            }
        }
    }

    fun isInWishlist(productId: String): Boolean {
        return _wishlistItems.value.any { it.id == productId }
    }

    override fun onCleared() {
        super.onCleared()
        cartListener?.remove()
        wishlistListener?.remove()
        addressListener?.remove()
        ordersListener?.remove()
        notifListener?.remove()
    }
}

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

    init {
        // First fetch to see if data exists
        fetchData()
        observeCart()
        observeWishlist()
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
                val firstDoc = snapshot.documents.firstOrNull()
                val existingImageUrl = firstDoc?.getString("imageUrl") ?: ""

                // Also check brands for old SVG/wikimedia logos
                val brandSnapshot = firestore.collection("brands").get().await()
                val firstBrand = brandSnapshot.documents.firstOrNull()
                val existingLogoUrl = firstBrand?.getString("logoUrl") ?: ""

                // Re-seed if: DB empty, old Unsplash URLs, OR old Wikimedia SVG brand logos
                val needsReseed = snapshot.isEmpty
                    || !existingImageUrl.contains("pexels.com")
                    || existingLogoUrl.contains("wikimedia")
                    || existingLogoUrl.contains(".svg")
                
                if (needsReseed) {
                    com.example.fashionclick.utils.MockDataSeeder.clearAndSeedDatabase { success ->
                        if (success) {
                            fetchFromFirebaseAfterSeed()
                        } else {
                            _isLoading.value = false
                        }
                    }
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
                _featuredProducts.value = allProducts.take(12)
                _trendingProducts.value = allProducts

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
        cartListener?.remove()
        cartListener = null
        wishlistListener?.remove()
        wishlistListener = null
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
    }
}

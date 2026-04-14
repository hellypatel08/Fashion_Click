package com.example.fashionclick.utils

import android.util.Log
import com.example.fashionclick.model.Banner
import com.example.fashionclick.model.Brand
import com.example.fashionclick.model.Category
import com.example.fashionclick.model.Product
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ─────────────────────────────────────────────────────────
// DummyJSON API Models
// ─────────────────────────────────────────────────────────

data class DummyProduct(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val discountPercentage: Double = 0.0,
    val rating: Double = 0.0,
    val stock: Int = 0,
    val brand: String? = null,
    val category: String = "",
    val thumbnail: String = "",
    val images: List<String> = emptyList()
)

data class DummyProductsResponse(
    val products: List<DummyProduct> = emptyList(),
    val total: Int = 0
)

// ─────────────────────────────────────────────────────────
// DummyJSON Retrofit Interface
// ─────────────────────────────────────────────────────────

interface DummyJsonApi {
    @GET("products/category/{category}")
    suspend fun getProductsByCategory(
        @Path("category") category: String,
        @Query("limit") limit: Int = 10
    ): DummyProductsResponse
}

// ─────────────────────────────────────────────────────────
// DummyJson Seeder — fetches real products, seeds Firebase
// ─────────────────────────────────────────────────────────

object DummyJsonSeeder {

    private val api: DummyJsonApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://dummyjson.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DummyJsonApi::class.java)
    }

    /**
     * Maps DummyJSON category slug → our subcategory ID
     */
    private val categoryMap = mapOf(
        "mens-shirts"     to Pair("cat1", "sub_m2"),   // Men → Shirts
        "tops"            to Pair("cat1", "sub_m1"),   // Men → T-Shirts
        "mens-shoes"      to Pair("cat5", "sub_f2"),   // Footwear → Casual
        "mens-watches"    to Pair("cat4", "sub_a2"),   // Accessories → Watches
        "womens-dresses"  to Pair("cat2", "sub_w1"),   // Women → Dresses
        "womens-bags"     to Pair("cat4", "sub_a1"),   // Accessories → Bags
        "womens-jewellery" to Pair("cat4", "sub_a4"),   // Accessories → Jewelry
        "womens-shoes"    to Pair("cat5", "sub_f5"),   // Footwear → Heels
        "womens-watches"  to Pair("cat4", "sub_a2"),   // Accessories → Watches
        "sunglasses"      to Pair("cat4", "sub_a3")    // Accessories → Sunglasses
    )

    /**
     *  Call from ProfileScreen "Seed Database" button.
     *  Fetches all fashion categories from DummyJSON, converts to
     *  our Product model with REAL matching images, and saves to Firestore.
     */
    suspend fun seedFromDummyJson(onProgress: (String) -> Unit, onComplete: (Boolean) -> Unit) {
        val db = FirebaseFirestore.getInstance()

        try {
            // 1. Clear existing products only (keep categories/banners from MockDataSeeder)
            onProgress("🧹 Clearing old products...")
            val oldProducts = db.collection("products").get().await()
            for (doc in oldProducts.documents) doc.reference.delete().await()

            // 2. Seed static categories, brands, banners first
            onProgress("📂 Setting up categories...")
            seedStaticData(db)

            // 3. Fetch & seed each fashion category from DummyJSON
            val allProducts = mutableListOf<Product>()

            for ((dummyCategory, mapping) in categoryMap) {
                onProgress("🌐 Fetching $dummyCategory...")
                try {
                    val response = api.getProductsByCategory(dummyCategory, limit = 8)
                    val products = response.products.map { it.toProduct(mapping.first, mapping.second) }
                    allProducts.addAll(products)
                    Log.d("DummyJsonSeeder", "Fetched ${products.size} from $dummyCategory")
                } catch (e: Exception) {
                    Log.e("DummyJsonSeeder", "Failed to fetch $dummyCategory: ${e.message}")
                }
            }

            // 4. Write all products to Firestore in batches of 400
            onProgress("💾 Saving ${allProducts.size} products to Firebase...")
            val batch = db.batch()
            for (product in allProducts) {
                batch.set(db.collection("products").document(product.id), product)
            }
            batch.commit().await()

            onProgress("✅ Done! ${allProducts.size} real products loaded.")
            onComplete(true)

        } catch (e: Exception) {
            Log.e("DummyJsonSeeder", "Seeding failed: ${e.message}", e)
            onComplete(false)
        }
    }

    // Convert DummyJSON product → our app's Product model
    private fun DummyProduct.toProduct(categoryLabel: String, subCategoryId: String): Product {
        val priceInRupees = (price * 84).toInt().toDouble() // USD → INR approx
        return Product(
            id = "djson_$id",
            title = title,
            brand = brand ?: "Fashion Brand",
            regularPrice = priceInRupees,
            discountPercentage = discountPercentage.toInt().coerceIn(0, 80),
            imageUrl = thumbnail, // ✅ Real product image from DummyJSON CDN
            rating = rating,
            reviewsCount = stock * 3, // approximate
            description = description,
            categoryLabel = when (categoryLabel) {
                "cat1" -> "Men"
                "cat2" -> "Women"
                "cat3" -> "Kids"
                "cat4" -> "Accessories"
                "cat5" -> "Footwear"
                else -> "Fashion"
            },
            subCategoryId = subCategoryId
        )
    }

    // Static categories, brands, banners (same as MockDataSeeder but cleaner)
    private suspend fun seedStaticData(db: FirebaseFirestore) {
        val batch = db.batch()

        val categories = listOf(
            Category("cat1", "Men",         "https://cdn.dummyjson.com/product-images/mens-shirts/blue-&-black-check-shirt/thumbnail.webp"),
            Category("cat2", "Women",       "https://cdn.dummyjson.com/product-images/womens-dresses/blue-&-silver-space-cadet-gradient-dress/thumbnail.webp"),
            Category("cat3", "Kids",        "https://cdn.dummyjson.com/product-images/tops/pale-pink-hoodie/thumbnail.webp"),
            Category("cat4", "Accessories", "https://cdn.dummyjson.com/product-images/mens-watches/brown-strap-watch/thumbnail.webp"),
            Category("cat5", "Footwear",    "https://cdn.dummyjson.com/product-images/mens-shoes/blue-suede-shoes/thumbnail.webp"),

            Category("sub_m1", "T-Shirts",    "https://cdn.dummyjson.com/product-images/tops/pale-pink-hoodie/thumbnail.webp", "cat1"),
            Category("sub_m2", "Shirts",      "https://cdn.dummyjson.com/product-images/mens-shirts/blue-&-black-check-shirt/thumbnail.webp", "cat1"),
            Category("sub_m3", "Jeans",       "https://cdn.dummyjson.com/product-images/mens-shirts/man-plaid-shirt/thumbnail.webp", "cat1"),
            Category("sub_m4", "Jackets",     "https://cdn.dummyjson.com/product-images/mens-shirts/man-short-sleeve-shirt/thumbnail.webp", "cat1"),
            Category("sub_m5", "Ethnic Wear", "https://cdn.dummyjson.com/product-images/mens-shirts/men-check-shirt/thumbnail.webp", "cat1"),
            Category("sub_m6", "Sportswear",  "https://cdn.dummyjson.com/product-images/tops/mens-fitness-t-shirt/thumbnail.webp", "cat1"),

            Category("sub_w1", "Dresses",      "https://cdn.dummyjson.com/product-images/womens-dresses/blue-&-silver-space-cadet-gradient-dress/thumbnail.webp", "cat2"),
            Category("sub_w2", "Tops",         "https://cdn.dummyjson.com/product-images/tops/pale-pink-hoodie/thumbnail.webp", "cat2"),
            Category("sub_w3", "Kurtis",       "https://cdn.dummyjson.com/product-images/womens-dresses/red-sleeveless-lace-dress/thumbnail.webp", "cat2"),
            Category("sub_w4", "Sarees",       "https://cdn.dummyjson.com/product-images/womens-dresses/heavy-silver-metal-cuff-dress/thumbnail.webp", "cat2"),
            Category("sub_w5", "Jeans & Pants","https://cdn.dummyjson.com/product-images/womens-dresses/cotton-dress/thumbnail.webp", "cat2"),
            Category("sub_w6", "Activewear",   "https://cdn.dummyjson.com/product-images/tops/mens-fitness-t-shirt/thumbnail.webp", "cat2"),

            Category("sub_k1", "Boys Wear",       "https://cdn.dummyjson.com/product-images/tops/pale-pink-hoodie/thumbnail.webp", "cat3"),
            Category("sub_k2", "Girls Wear",      "https://cdn.dummyjson.com/product-images/womens-dresses/cotton-dress/thumbnail.webp", "cat3"),
            Category("sub_k3", "Infant Clothing", "https://cdn.dummyjson.com/product-images/tops/pale-pink-hoodie/thumbnail.webp", "cat3"),
            Category("sub_k4", "School Wear",     "https://cdn.dummyjson.com/product-images/mens-shirts/blue-&-black-check-shirt/thumbnail.webp", "cat3"),
            Category("sub_k5", "Toys",            "https://cdn.dummyjson.com/product-images/mens-shirts/gigabyte-aorus-men-tshirt/thumbnail.webp", "cat3"),

            Category("sub_a1", "Bags",       "https://cdn.dummyjson.com/product-images/womens-bags/black-leather-hand-bag/thumbnail.webp", "cat4"),
            Category("sub_a2", "Watches",    "https://cdn.dummyjson.com/product-images/mens-watches/brown-strap-watch/thumbnail.webp", "cat4"),
            Category("sub_a3", "Sunglasses", "https://cdn.dummyjson.com/product-images/sunglasses/black-lens-luxe-sunglasses/thumbnail.webp", "cat4"),
            Category("sub_a4", "Jewelry",    "https://cdn.dummyjson.com/product-images/womens-jewellery/diamond-ring/thumbnail.webp", "cat4"),
            Category("sub_a5", "Belts",      "https://cdn.dummyjson.com/product-images/mens-watches/brown-strap-watch/thumbnail.webp", "cat4"),

            Category("sub_f1", "Sneakers",     "https://cdn.dummyjson.com/product-images/mens-shoes/blue-suede-shoes/thumbnail.webp", "cat5"),
            Category("sub_f2", "Casual Shoes", "https://cdn.dummyjson.com/product-images/mens-shoes/blue-suede-shoes/thumbnail.webp", "cat5"),
            Category("sub_f3", "Formal Shoes", "https://cdn.dummyjson.com/product-images/mens-shoes/white-lace-up-shoe/thumbnail.webp", "cat5"),
            Category("sub_f4", "Sandals",      "https://cdn.dummyjson.com/product-images/womens-shoes/pointed-ballet-flat/thumbnail.webp", "cat5"),
            Category("sub_f5", "Heels",        "https://cdn.dummyjson.com/product-images/womens-shoes/sandals-with-wedge/thumbnail.webp", "cat5"),
            Category("sub_f6", "Sports Shoes", "https://cdn.dummyjson.com/product-images/mens-shoes/running-shoes/thumbnail.webp", "cat5")
        )
        categories.forEach { batch.set(db.collection("categories").document(it.id), it) }

        val brands = listOf(
            Brand("b1", "Nike",          "https://cdn.dummyjson.com/product-images/mens-shoes/running-shoes/thumbnail.webp"),
            Brand("b2", "Adidas",        "https://cdn.dummyjson.com/product-images/mens-shoes/blue-suede-shoes/thumbnail.webp"),
            Brand("b3", "Zara",          "https://cdn.dummyjson.com/product-images/womens-dresses/blue-&-silver-space-cadet-gradient-dress/thumbnail.webp"),
            Brand("b4", "H&M",           "https://cdn.dummyjson.com/product-images/tops/pale-pink-hoodie/thumbnail.webp"),
            Brand("b5", "Levi's",        "https://cdn.dummyjson.com/product-images/mens-shirts/man-plaid-shirt/thumbnail.webp"),
            Brand("b6", "Fossil",        "https://cdn.dummyjson.com/product-images/mens-watches/brown-strap-watch/thumbnail.webp"),
            Brand("b7", "Luxury Brands", "https://cdn.dummyjson.com/product-images/womens-bags/black-leather-hand-bag/thumbnail.webp"),
            Brand("b8", "Suncraft",      "https://cdn.dummyjson.com/product-images/sunglasses/black-lens-luxe-sunglasses/thumbnail.webp")
        )
        brands.forEach { batch.set(db.collection("brands").document(it.id), it) }

        val banners = listOf(
            Banner("ban1", "New Season Arrivals",  "https://cdn.dummyjson.com/product-images/womens-dresses/blue-&-silver-space-cadet-gradient-dress/1.webp", "new"),
            Banner("ban2", "Men's Style Edit",     "https://cdn.dummyjson.com/product-images/mens-shirts/blue-&-black-check-shirt/1.webp", "men"),
            Banner("ban3", "Women's Luxe",         "https://cdn.dummyjson.com/product-images/womens-bags/black-leather-hand-bag/1.webp", "women"),
            Banner("ban4", "Footwear Festival",    "https://cdn.dummyjson.com/product-images/mens-shoes/blue-suede-shoes/1.webp", "footwear"),
            Banner("ban5", "Accessories Drop",     "https://cdn.dummyjson.com/product-images/sunglasses/black-lens-luxe-sunglasses/1.webp", "accessories")
        )
        banners.forEach { batch.set(db.collection("banners").document(it.id), it) }

        batch.commit().await()
    }
}

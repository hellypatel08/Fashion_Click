package com.example.fashionclick.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.fashionclick.R
import com.example.fashionclick.model.*
import com.example.fashionclick.ui.components.ProductCard
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.SecondaryBlack
import com.example.fashionclick.ui.theme.SurfaceLight
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.viewmodel.HomeViewModel
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onProductClick: (String) -> Unit = {},
    onWishlistClick: () -> Unit = {},
    onCategoryClick: (String) -> Unit = {}
) {
    val banners by viewModel.banners.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val allProducts by viewModel.allProducts.collectAsState()
    val featuredProducts by viewModel.featuredProducts.collectAsState()
    val trendingProducts by viewModel.trendingProducts.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    // Flash sale products = highest discount items
    val flashSaleProducts = remember(allProducts) {
        allProducts.filter { it.discountPercentage >= 20 }.sortedByDescending { it.discountPercentage }.take(10)
    }

    // Show spinner if loading OR if data hasn't arrived yet (covers seeding race condition)
    if (isLoading || (banners.isEmpty() && allProducts.isEmpty())) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = PrimaryPink, strokeWidth = 3.dp)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Loading FashionClick...",
                    fontSize = 14.sp,
                    color = PrimaryPink,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceLight)
        ) {
            HomeAppBar(onWishlistClick = onWishlistClick)

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(2) }) {
                    Column {
                        if (banners.isNotEmpty()) {
                            BannerCarousel(banners)
                        }
                        Spacer(modifier = Modifier.height(20.dp))

                        // ── Flash Sale Section ──────────────────────
                        if (flashSaleProducts.isNotEmpty()) {
                            FlashSaleSection(
                                products = flashSaleProducts,
                                onProductClick = onProductClick,
                                wishlistItems = wishlistItems,
                                onWishlistToggle = { viewModel.toggleWishlist(it) }
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        if (categories.isNotEmpty()) {
                            CategoriesSection(
                                categories = categories,
                                allProducts = allProducts,
                                onCategoryClick = onCategoryClick
                            )
                        }
                        if (featuredProducts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(28.dp))
                            SectionTitle("Featured Products")
                            FeaturedProductsSection(
                                products = featuredProducts,
                                onProductClick = onProductClick,
                                wishlistItems = wishlistItems,
                                onWishlistToggle = { viewModel.toggleWishlist(it) }
                            )
                        }
                        if (trendingProducts.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(28.dp))
                            SectionTitle("Trending Styles")
                        }
                    }
                }

                items(trendingProducts) { product ->
                    ProductCard(
                        product = product,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onProductClick(product.id) },
                        isWishlisted = wishlistItems.any { it.id == product.id },
                        onWishlistClick = { viewModel.toggleWishlist(product) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeAppBar(onWishlistClick: () -> Unit = {}) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Circular Logo
                Image(
                    painter = painterResource(id = R.drawable.ic_logo),
                    contentDescription = "App Logo",
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                )
            }

            // High-end icons like Myntra/Ajio
            Row {
                IconButton(onClick = onWishlistClick) {
                    Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Wishlist", tint = SecondaryBlack)
                }
                IconButton(onClick = { /* Notifications logic */ }) {
                    Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = SecondaryBlack)
                }
            }
        }
    }
}

@Composable
fun BannerCarousel(banners: List<Banner>) {
    val pagerState = rememberPagerState(pageCount = { banners.size })

    LaunchedEffect(banners) {
        if (banners.isNotEmpty()) {
            while (true) {
                delay(3000)
                val nextPage = (pagerState.currentPage + 1) % banners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            AsyncImage(
                model = banners[page].imageUrl,
                contentDescription = banners[page].title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Pager Indicators
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            repeat(banners.size) { iteration ->
                val color = if (pagerState.currentPage == iteration) PrimaryPink else Color.White.copy(alpha = 0.5f)
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(color)
                )
            }
        }
    }
}

@Composable
fun CategoriesSection(
    categories: List<Category>,
    allProducts: List<Product> = emptyList(),
    onCategoryClick: (String) -> Unit = {}
) {
    val mainCategories = categories.filter { it.parentId == null }
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    ) {
        items(mainCategories) { category ->
            val subCategoryIds = categories.filter { it.parentId == category.id }.map { it.id }
            val productCount = allProducts.count {
                it.subCategoryId in subCategoryIds || it.categoryLabel == category.title
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onCategoryClick(category.id) }
            ) {
                Box(
                    modifier = Modifier
                        .size(70.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.dp, Color.LightGray.copy(alpha = 0.2f), CircleShape)
                ) {
                    AsyncImage(
                        model = category.imageUrl,
                        contentDescription = category.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = category.title,
                    fontSize = 13.sp,
                    color = TextPrimaryLight,
                    fontWeight = FontWeight.SemiBold
                )
                if (productCount > 0) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .background(PrimaryPink.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "$productCount",
                            fontSize = 10.sp,
                            color = PrimaryPink,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FeaturedProductsSection(
    products: List<Product>, 
    onProductClick: (String) -> Unit = {},
    wishlistItems: List<Product> = emptyList(),
    onWishlistToggle: (Product) -> Unit = {}
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp)
    ) {
        items(products) { product ->
            ProductCard(
                product = product, 
                onClick = { onProductClick(product.id) },
                isWishlisted = wishlistItems.any { it.id == product.id },
                onWishlistClick = { onWishlistToggle(product) }
            )
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 20.sp,
        fontWeight = FontWeight.ExtraBold,
        color = TextPrimaryLight,
        modifier = Modifier.padding(horizontal = 0.dp, vertical = 8.dp)
    )
}

@Composable
fun FlashSaleSection(
    products: List<Product>,
    onProductClick: (String) -> Unit,
    wishlistItems: List<Product>,
    onWishlistToggle: (Product) -> Unit
) {
    // Basic countdown timer (placeholder for visual logic)
    var timeLeft by remember { mutableLongStateOf(24L * 60 * 60 * 1000) } // 24 hours in ms
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            kotlinx.coroutines.delay(1000)
            timeLeft -= 1000
        }
    }
    
    val hours = (timeLeft / (1000 * 60 * 60)).toString().padStart(2, '0')
    val minutes = ((timeLeft / (1000 * 60)) % 60).toString().padStart(2, '0')
    val seconds = ((timeLeft / 1000) % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFFFF9A9E), Color(0xFFFECFEF))
                )
            )
            .padding(vertical = 16.dp, horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FlashOn, contentDescription = "Flash Sale", tint = PrimaryPink)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Flash Sale", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TimeBox(hours)
                Text(":", fontWeight = FontWeight.Bold, color = PrimaryPink)
                TimeBox(minutes)
                Text(":", fontWeight = FontWeight.Bold, color = PrimaryPink)
                TimeBox(seconds)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(products) { product ->
                ProductCard(
                    product = product,
                    onClick = { onProductClick(product.id) },
                    isWishlisted = wishlistItems.any { it.id == product.id },
                    onWishlistClick = { onWishlistToggle(product) }
                )
            }
        }
    }
}

@Composable
fun TimeBox(time: String) {
    Box(
        modifier = Modifier
            .background(Color.White, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Text(time, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryPink)
    }
}

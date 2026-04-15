package com.example.fashionclick.ui.screens.search

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionclick.ui.components.ProductCard
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.SecondaryBlack
import com.example.fashionclick.ui.theme.SurfaceLight
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight
import com.example.fashionclick.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onProductClick: (String) -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onBrandClick: (String) -> Unit = {}
) {
    val categories by viewModel.categories.collectAsState()
    val trendingProducts by viewModel.trendingProducts.collectAsState()
    val popularBrands by viewModel.popularBrands.collectAsState()
    val wishlistItems by viewModel.wishlistItems.collectAsState()
    
    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    val recentSearches = listOf("Nike Shoes", "Denim Jacket", "Kurti", "Summer Dress")
    val trendingSearches = listOf("Summer Dresses", "Oversized T-Shirts", "Sneakers", "Watches")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
    ) {
        // Sticky Search Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 4.dp
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(30.dp),
                placeholder = { Text("Search products, brands...", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = PrimaryPink)
                },
                trailingIcon = {
                    Row(modifier = Modifier.padding(end = 8.dp)) {
                        IconButton(onClick = { /* Voice Search */ }) {
                            Icon(Icons.Default.Mic, contentDescription = "Mic", tint = TextSecondaryLight)
                        }
                        IconButton(onClick = { /* Image Search */ }) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Camera", tint = TextSecondaryLight)
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryPink,
                    unfocusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
                    unfocusedContainerColor = Color(0xFFF5F5F5),
                    focusedContainerColor = Color(0xFFF5F5F5)
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() })
            )
        }

        // Scrollable Content
        AnimatedContent(targetState = searchQuery.isNotEmpty(), label = "SearchState") { isSearching ->
            if (isSearching) {
                // Determine if we have results (simple mock filtering against fetched data)
                val filteredProducts = trendingProducts.filter { 
                    it.title.contains(searchQuery, ignoreCase = true) || 
                    it.brand.contains(searchQuery, ignoreCase = true) 
                }
                
                if (filteredProducts.isEmpty()) {
                    // Empty State
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Search,
                            contentDescription = "No Results",
                            modifier = Modifier.size(100.dp),
                            tint = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No results found",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = SecondaryBlack
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Try searching for something else.",
                            fontSize = 14.sp,
                            color = TextSecondaryLight,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // Search Results
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredProducts) { product ->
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
            } else {
                // Default Hub State
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    item {
                        // Recent Searches
                        Column(modifier = Modifier.padding(vertical = 16.dp)) {
                            Text(
                                text = "Recent Searches",
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(recentSearches) { search ->
                                    AssistChip(
                                        onClick = { searchQuery = search; focusManager.clearFocus() },
                                        label = { Text(search) },
                                        trailingIcon = {
                                            Icon(
                                                Icons.Default.Close,
                                                contentDescription = "Remove",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(16.dp),
                                        border = AssistChipDefaults.assistChipBorder(borderColor = Color.LightGray.copy(alpha = 0.5f), enabled = true)
                                    )
                                }
                            }
                        }
                    }

                    item {
                        // Trending Searches
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Trending Now \uD83D\uDD25",
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            trendingSearches.forEach { trend ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { searchQuery = trend; focusManager.clearFocus() }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(Color(0xFFF5F5F5), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.TrendingUp, contentDescription = "Trending", tint = PrimaryPink, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Text(text = trend, fontSize = 16.sp, color = TextPrimaryLight)
                                }
                            }
                        }
                    }

                    if (categories.isNotEmpty()) {
                        item {
                            val mainCategories = categories.filter { it.parentId == null }
                            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                                Text(
                                    text = "Categories",
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryLight,
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp)
                                ) {
                                    items(mainCategories) { category ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.clickable { onCategoryClick(category.id) }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(64.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.White)
                                            ) {
                                                AsyncImage(
                                                    model = category.imageUrl,
                                                    contentDescription = category.title,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = category.title,
                                                fontSize = 12.sp,
                                                color = TextPrimaryLight,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (popularBrands.isNotEmpty()) {
                        item {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Popular Brands",
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryLight,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )
                                val chunkedBrands = popularBrands.chunked(2)
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    chunkedBrands.forEach { rowBrands ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            rowBrands.forEach { brand ->
                                            Card(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(110.dp)
                                                        .clickable { onBrandClick(brand.name) },
                                                    shape = RoundedCornerShape(16.dp),
                                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                                ) {
                                                    Box(modifier = Modifier.fillMaxSize()) {
                                                        // Full-bleed brand image
                                                        AsyncImage(
                                                            model = brand.logoUrl,
                                                            contentDescription = brand.name,
                                                            modifier = Modifier.fillMaxSize(),
                                                            contentScale = ContentScale.Crop
                                                        )
                                                        // Dark gradient overlay so text is readable
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .background(
                                                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                                                        colors = listOf(
                                                                            Color.Transparent,
                                                                            Color.Black.copy(alpha = 0.65f)
                                                                        )
                                                                    )
                                                                )
                                                        )
                                                        // Brand name pinned at bottom
                                                        Text(
                                                            text = brand.name,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 15.sp,
                                                            color = Color.White,
                                                            modifier = Modifier
                                                                .align(Alignment.BottomStart)
                                                                .padding(10.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            if (rowBrands.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (trendingProducts.isNotEmpty()) {
                        item {
                            Column(modifier = Modifier.padding(vertical = 16.dp)) {
                                Text(
                                    text = "Recommended for You",
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryLight,
                                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    items(trendingProducts) { product ->
                                        ProductCard(
                                            product = product,
                                            onClick = { onProductClick(product.id) },
                                            isWishlisted = wishlistItems.any { it.id == product.id },
                                            onWishlistClick = { viewModel.toggleWishlist(product) }
                                        )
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

package com.example.fashionclick.ui.screens.product

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionclick.model.Product
import com.example.fashionclick.ui.components.ProductCard
import com.example.fashionclick.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListingScreen(
    categoryTitle: String,
    products: List<Product>,
    subCategories: List<com.example.fashionclick.model.Category> = emptyList(),
    wishlistItems: List<Product>,
    onToggleWishlist: (Product) -> Unit,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit
) {
    var selectedSubCategoryId by remember { mutableStateOf<String?>(null) }
    var selectedSortOrder by remember { mutableStateOf("Newest") }
    var selectedBrands by remember { mutableStateOf<Set<String>>(emptySet()) }
    
    val sheetState = rememberModalBottomSheetState()
    var showBottomSheet by remember { mutableStateOf(false) }

    // Logic: Filter and then Sort
    val processedProducts = remember(products, selectedSubCategoryId, selectedSortOrder, selectedBrands) {
        var result = if (selectedSubCategoryId == null) {
            products
        } else {
            products.filter { it.subCategoryId == selectedSubCategoryId }
        }

        // Brand filtering
        if (selectedBrands.isNotEmpty()) {
            result = result.filter { it.brand in selectedBrands }
        }

        // Sorting
        when (selectedSortOrder) {
            "Price: Low to High" -> result.sortedBy { it.finalPrice }
            "Price: High to Low" -> result.sortedByDescending { it.finalPrice }
            "Rating" -> result.sortedByDescending { it.rating }
            else -> result.reversed() // Assumed newest at end
        }
    }

    val displayTitle = if (selectedSubCategoryId == null) {
        categoryTitle
    } else {
        subCategories.find { it.id == selectedSubCategoryId }?.title ?: categoryTitle
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = displayTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryLight
                        )
                        Text(
                            text = "${processedProducts.size} items",
                            fontSize = 12.sp,
                            color = TextSecondaryLight
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showBottomSheet = true }) {
                        Icon(Icons.Default.Sort, contentDescription = "Sort & Filter", tint = PrimaryPink)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .background(SurfaceLight)
        ) {
            // Filter Chips Section
            if (subCategories.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // "All" Chip
                    item {
                        FilterChip(
                            selected = selectedSubCategoryId == null,
                            onClick = { selectedSubCategoryId = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF6D4C41),
                                selectedLabelColor = Color.White,
                                containerColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = Color.LightGray.copy(alpha = 0.5f),
                                selected = selectedSubCategoryId == null,
                                enabled = true
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }

                    items(subCategories) { sub ->
                        FilterChip(
                            selected = selectedSubCategoryId == sub.id,
                            onClick = { selectedSubCategoryId = sub.id },
                            label = { Text(sub.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF6D4C41),
                                selectedLabelColor = Color.White,
                                containerColor = Color.White
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                borderColor = Color.LightGray.copy(alpha = 0.5f),
                                selected = selectedSubCategoryId == sub.id,
                                enabled = true
                            ),
                            shape = RoundedCornerShape(20.dp)
                        )
                    }
                }
            }

            if (processedProducts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No products found for these filters.", color = TextSecondaryLight)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(processedProducts) { product ->
                        ProductCard(
                            product = product,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onProductClick(product.id) },
                            isWishlisted = wishlistItems.any { it.id == product.id },
                            onWishlistClick = { onToggleWishlist(product) }
                        )
                    }
                }
            }
        }

        // Sort & Filter Bottom Sheet
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                SortFilterContent(
                    selectedSort = selectedSortOrder,
                    onSortSelect = { selectedSortOrder = it },
                    availableBrands = products.map { it.brand }.distinct().sorted(),
                    selectedBrands = selectedBrands,
                    onBrandToggle = { brand ->
                        selectedBrands = if (brand in selectedBrands) {
                            selectedBrands - brand
                        } else {
                            selectedBrands + brand
                        }
                    },
                    onApply = { showBottomSheet = false }
                )
            }
        }
    }
}

@Composable
fun SortFilterContent(
    selectedSort: String,
    onSortSelect: (String) -> Unit,
    availableBrands: List<String>,
    selectedBrands: Set<String>,
    onBrandToggle: (String) -> Unit,
    onApply: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp)
    ) {
        Text("Sort By", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
        Spacer(modifier = Modifier.height(16.dp))
        
        val sortOptions = listOf("Newest", "Price: Low to High", "Price: High to Low", "Rating")
        sortOptions.forEach { option ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSortSelect(option) }
                    .padding(vertical = 12.dp)
            ) {
                RadioButton(
                    selected = selectedSort == option,
                    onClick = { onSortSelect(option) },
                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryPink)
                )
                Text(option, modifier = Modifier.padding(start = 12.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(24.dp))

        Text("Filter by Brand", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(availableBrands) { brand ->
                FilterChip(
                    selected = brand in selectedBrands,
                    onClick = { onBrandToggle(brand) },
                    label = { Text(brand) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPink,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onApply,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = SecondaryBlack),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Apply Filters", fontWeight = FontWeight.Bold)
        }
    }
}

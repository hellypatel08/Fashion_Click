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
import androidx.compose.material.icons.filled.FilterList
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
import kotlin.math.roundToInt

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
    var selectedSizes by remember { mutableStateOf<Set<String>>(emptySet()) }

    val minPrice = remember(products) { products.minOfOrNull { it.finalPrice.toFloat() } ?: 0f }
    val maxPrice = remember(products) { products.maxOfOrNull { it.finalPrice.toFloat() } ?: 10000f }
    var priceRange by remember(minPrice, maxPrice) { mutableStateOf(minPrice..maxPrice) }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showBottomSheet by remember { mutableStateOf(false) }

    // Active filter count badge
    val activeFilterCount = remember(selectedBrands, selectedSizes, priceRange, minPrice, maxPrice) {
        var count = 0
        if (selectedBrands.isNotEmpty()) count++
        if (selectedSizes.isNotEmpty()) count++
        if (priceRange.start > minPrice || priceRange.endInclusive < maxPrice) count++
        count
    }

    val processedProducts = remember(
        products, selectedSubCategoryId, selectedSortOrder, selectedBrands, selectedSizes, priceRange
    ) {
        var result = if (selectedSubCategoryId == null) products
                     else products.filter { it.subCategoryId == selectedSubCategoryId }

        if (selectedBrands.isNotEmpty()) result = result.filter { it.brand in selectedBrands }
        if (selectedSizes.isNotEmpty()) {
            result = result.filter { product -> product.sizes.any { it in selectedSizes } }
        }
        result = result.filter {
            it.finalPrice >= priceRange.start && it.finalPrice <= priceRange.endInclusive
        }

        when (selectedSortOrder) {
            "Price: Low to High" -> result.sortedBy { it.finalPrice }
            "Price: High to Low" -> result.sortedByDescending { it.finalPrice }
            "Rating"             -> result.sortedByDescending { it.rating }
            else                 -> result.reversed()
        }
    }

    val displayTitle = if (selectedSubCategoryId == null) categoryTitle
                       else subCategories.find { it.id == selectedSubCategoryId }?.title ?: categoryTitle

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(displayTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                        Text("${processedProducts.size} items", fontSize = 12.sp, color = TextSecondaryLight)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { showBottomSheet = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = PrimaryPink)
                        }
                        if (activeFilterCount > 0) {
                            Badge(
                                modifier = Modifier.align(Alignment.TopEnd).offset(x = (-4).dp, y = 4.dp),
                                containerColor = PrimaryPink
                            ) { Text("$activeFilterCount", fontSize = 10.sp) }
                        }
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
            // ── Subcategory filter chips ───────────────────────────
            if (subCategories.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedSubCategoryId == null,
                            onClick = { selectedSubCategoryId = null },
                            label = { Text("All") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SecondaryBlack,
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
                                selectedContainerColor = SecondaryBlack,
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

            // ── Product grid ───────────────────────────────────────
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

        // ── Filter & Sort Bottom Sheet ─────────────────────────────
        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(top = 12.dp, bottom = 8.dp)
                            .width(40.dp)
                            .height(4.dp)
                            .background(Color.LightGray, RoundedCornerShape(2.dp))
                    )
                }
            ) {
                EnhancedFilterContent(
                    selectedSort = selectedSortOrder,
                    onSortSelect = { selectedSortOrder = it },
                    availableBrands = products.map { it.brand }.distinct().sorted(),
                    selectedBrands = selectedBrands,
                    onBrandToggle = { brand ->
                        selectedBrands = if (brand in selectedBrands) selectedBrands - brand
                                        else selectedBrands + brand
                    },
                    availableSizes = listOf("XS", "S", "M", "L", "XL", "XXL"),
                    selectedSizes = selectedSizes,
                    onSizeToggle = { size ->
                        selectedSizes = if (size in selectedSizes) selectedSizes - size
                                       else selectedSizes + size
                    },
                    priceRange = priceRange,
                    minPrice = minPrice,
                    maxPrice = maxPrice,
                    onPriceRangeChange = { priceRange = it },
                    onClearAll = {
                        selectedBrands = emptySet()
                        selectedSizes = emptySet()
                        priceRange = minPrice..maxPrice
                        selectedSortOrder = "Newest"
                    },
                    onApply = { showBottomSheet = false }
                )
            }
        }
    }
}

// ── Enhanced Filter Bottom Sheet Content ──────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnhancedFilterContent(
    selectedSort: String,
    onSortSelect: (String) -> Unit,
    availableBrands: List<String>,
    selectedBrands: Set<String>,
    onBrandToggle: (String) -> Unit,
    availableSizes: List<String>,
    selectedSizes: Set<String>,
    onSizeToggle: (String) -> Unit,
    priceRange: ClosedFloatingPointRange<Float>,
    minPrice: Float,
    maxPrice: Float,
    onPriceRangeChange: (ClosedFloatingPointRange<Float>) -> Unit,
    onClearAll: () -> Unit,
    onApply: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 40.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sort & Filter", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
            TextButton(onClick = onClearAll) {
                Text("Clear All", color = PrimaryPink, fontWeight = FontWeight.SemiBold)
            }
        }

        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(20.dp))

        // ── Sort By ──────────────────────────────────────────────
        Text("Sort By", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
        Spacer(modifier = Modifier.height(10.dp))
        val sortOptions = listOf("Newest", "Price: Low to High", "Price: High to Low", "Rating")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(sortOptions) { option ->
                FilterChip(
                    selected = selectedSort == option,
                    onClick = { onSortSelect(option) },
                    label = { Text(option, fontSize = 13.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryPink,
                        selectedLabelColor = Color.White,
                        containerColor = Color(0xFFF5F5F5)
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedSort == option,
                        borderColor = Color.Transparent,
                        selectedBorderColor = Color.Transparent
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(20.dp))

        // ── Price Range ──────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Price Range", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
            Text(
                "₹${priceRange.start.roundToInt()} – ₹${priceRange.endInclusive.roundToInt()}",
                fontSize = 13.sp,
                color = PrimaryPink,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (minPrice < maxPrice) {
            RangeSlider(
                value = priceRange,
                onValueChange = onPriceRangeChange,
                valueRange = minPrice..maxPrice,
                colors = SliderDefaults.colors(
                    thumbColor = PrimaryPink,
                    activeTrackColor = PrimaryPink,
                    inactiveTrackColor = PrimaryPink.copy(alpha = 0.2f)
                )
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("₹${minPrice.roundToInt()}", fontSize = 11.sp, color = TextSecondaryLight)
                Text("₹${maxPrice.roundToInt()}", fontSize = 11.sp, color = TextSecondaryLight)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(20.dp))

        // ── Size Filter ──────────────────────────────────────────
        Text("Size", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            availableSizes.forEach { size ->
                val isSelected = size in selectedSizes
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (isSelected) PrimaryPink else Color(0xFFF5F5F5),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onSizeToggle(size) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = size,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else TextPrimaryLight
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(20.dp))

        // ── Brand Filter ─────────────────────────────────────────
        if (availableBrands.isNotEmpty()) {
            Text("Brand", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(availableBrands) { brand ->
                    FilterChip(
                        selected = brand in selectedBrands,
                        onClick = { onBrandToggle(brand) },
                        label = { Text(brand, fontSize = 13.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPink,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFF5F5F5)
                        ),
                        shape = RoundedCornerShape(20.dp),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = brand in selectedBrands,
                            borderColor = Color.Transparent,
                            selectedBorderColor = Color.Transparent
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(28.dp))
        }

        // ── Apply Button ──────────────────────────────────────────
        Button(
            onClick = onApply,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Apply Filters", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

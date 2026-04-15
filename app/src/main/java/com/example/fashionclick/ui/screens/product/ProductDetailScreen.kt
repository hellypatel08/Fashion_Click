package com.example.fashionclick.ui.screens.product

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.fashionclick.model.Product
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.SecondaryBlack
import com.example.fashionclick.ui.theme.SurfaceLight
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight

private val BrandBrown    = Color(0xFF7B5C3E)
private val ChipSelected  = Color(0xFF4A2E1A)
private val ChipUnselected = Color(0xFFF0EBE4)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    product: Product,
    allProducts: List<Product> = emptyList(),
    onBack: () -> Unit,
    onProductClick: (String) -> Unit = {},
    onAddToCart: (Product, Int, String, String) -> Unit = { _, _, _, _ -> },
    isWishlisted: Boolean = false,
    onToggleWishlist: (Product) -> Unit = {}
) {
    var selectedSizeIdx by remember { mutableStateOf(0) }
    var selectedColorIdx by remember { mutableStateOf(0) }
    var descExpanded    by remember { mutableStateOf(false) }
    var addedToCart     by remember { mutableStateOf(false) }
    var showSizeGuide   by remember { mutableStateOf(false) }
    var primaryImage    by remember { mutableStateOf(product.imageUrl) }
    val scrollState = rememberScrollState()

    val galleryUrls = remember(product) {
        if (product.imageUrls.isNotEmpty()) {
            product.imageUrls
        } else {
            // Generate varied image locks for same keyword/category
            listOf(
                product.imageUrl,
                product.imageUrl.replace(Regex("lock=\\d+"), "lock=1"),
                product.imageUrl.replace(Regex("lock=\\d+"), "lock=2"),
                product.imageUrl.replace(Regex("lock=\\d+"), "lock=3"),
                product.imageUrl.replace(Regex("lock=\\d+"), "lock=4")
            )
        }
    }

    val sizes = product.sizes.ifEmpty { listOf("S", "M", "L", "XL", "XXL", "XXXL") }
    val colors = product.colors.ifEmpty {
        listOf("#7B5C3E", "#2C2C2C", "#F5F5DC", "#C8A97E")
    }
    val categoryLabel = product.categoryLabel.ifEmpty { "${product.brand}'s Style" }
    val description = product.description.ifEmpty {
        "This premium ${product.title} is crafted for those who value style and comfort. " +
        "Made with high-quality materials, it offers a perfect fit and long-lasting durability " +
        "for all-day wear. Ideal for both casual outings and formal occasions."
    }
    val colorNames = listOf("Brown", "Black", "Cream", "Tan", "White", "Grey", "Blue", "Red")

    // ── Root Box: scroll content + floating overlays ──────────────────
    Box(modifier = Modifier
        .fillMaxSize()
        .background(SurfaceLight)
    ) {

        // ── Scrollable body ───────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 90.dp)
        ) {

            // Hero image (no buttons here — they are overlaid outside scroll)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                AsyncImage(
                    model = primaryImage,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                // soft gradient at top so overlaid buttons stay readable
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(0.40f), Color.Transparent)
                            )
                        )
                )
                // Discount badge
                if (product.discountPercentage > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                            .background(PrimaryPink, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            "${product.discountPercentage}% OFF",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // ── Thumbnail strip ───────────────────────────────────────
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(galleryUrls) { index, url ->
                    val selected = primaryImage == url
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                width = if (selected) 2.dp else 0.dp,
                                color = if (selected) BrandBrown else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { primaryImage = url }
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // ── Info section ──────────────────────────────────────────
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)) {

                // Category + Rating row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(categoryLabel, fontSize = 13.sp, color = TextSecondaryLight)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "${product.rating}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryLight
                        )
                        Text(
                            " (${product.reviewsCount})",
                            fontSize = 12.sp,
                            color = TextSecondaryLight
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))

                Text(
                    product.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight
                )

                Spacer(Modifier.height(16.dp))
                Divider(color = Color(0xFFEEEEEE))
                Spacer(Modifier.height(16.dp))

                // Description
                Text("Product Details", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                Spacer(Modifier.height(8.dp))
                val shortDesc = if (description.length > 110) description.take(110) + "…" else description
                Text(
                    text = buildAnnotatedString {
                        append(if (descExpanded) description else shortDesc)
                        if (!descExpanded && description.length > 110) {
                            append("  ")
                            withStyle(SpanStyle(color = BrandBrown, fontWeight = FontWeight.SemiBold)) {
                                append("Read more")
                            }
                        }
                    },
                    fontSize = 13.sp,
                    color = TextSecondaryLight,
                    lineHeight = 20.sp,
                    modifier = Modifier.clickable { descExpanded = !descExpanded }
                )

                Spacer(Modifier.height(20.dp))
                Divider(color = Color(0xFFEEEEEE))
                Spacer(Modifier.height(20.dp))

                // Size selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Select Size", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Text(
                        "Size Guide 📏",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryPink,
                        modifier = Modifier.clickable { showSizeGuide = true }
                    )
                }
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    itemsIndexed(sizes) { index, size ->
                        val isSelected = selectedSizeIdx == index
                        val bg by animateColorAsState(
                            targetValue = if (isSelected) ChipSelected else ChipUnselected,
                            animationSpec = tween(200), label = "sz"
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(bg)
                                .clickable { selectedSizeIdx = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                size,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else TextPrimaryLight
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Color selector
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Select Color : ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Text(
                        colorNames.getOrElse(selectedColorIdx) { "Brown" },
                        fontSize = 15.sp,
                        color = BrandBrown,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(colors) { index, hex ->
                        val parsed = try {
                            Color(android.graphics.Color.parseColor(hex))
                        } catch (e: Exception) { Color.Gray }
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(parsed)
                                .border(
                                    width = if (selectedColorIdx == index) 3.dp else 1.dp,
                                    color = if (selectedColorIdx == index) BrandBrown else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { selectedColorIdx = index }
                        )
                    }
                }
                Spacer(Modifier.height(24.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(Modifier.height(16.dp))

                // You May Also Like Section
                val relatedProducts = remember(allProducts) {
                    allProducts.filter { it.subCategoryId == product.subCategoryId && it.id != product.id }.take(6)
                }
                if (relatedProducts.isNotEmpty()) {
                    Text("You May Also Like", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(relatedProducts.size) { i ->
                            val relatedProduct = relatedProducts[i]
                            com.example.fashionclick.ui.components.ProductCard(
                                product = relatedProduct,
                                onClick = { onProductClick(relatedProduct.id) },
                                isWishlisted = false
                            )
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                }
            }
        }

        // ── FLOATING BACK BUTTON — outside scroll, always on top ─────────
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(start = 12.dp, top = 40.dp)
                .align(Alignment.TopStart)
                .zIndex(10f)
                .size(42.dp)
                .background(Color.White.copy(alpha = 0.92f), CircleShape)
        ) {
            Icon(
                Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = SecondaryBlack,
                modifier = Modifier.size(22.dp)
            )
        }

        // ── "Product Details" title — floating center ────────────────────
        Text(
            text = "Product Details",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
                .zIndex(10f)
        )

        // ── FLOATING WISHLIST BUTTON — outside scroll, always on top ─────
        val heartColor by animateColorAsState(
            targetValue = if (isWishlisted) PrimaryPink else SecondaryBlack,
            animationSpec = tween(300), label = "heart"
        )
        IconButton(
            onClick = { onToggleWishlist(product) },
            modifier = Modifier
                .padding(end = 12.dp, top = 40.dp)
                .align(Alignment.TopEnd)
                .zIndex(10f)
                .size(42.dp)
                .background(Color.White.copy(alpha = 0.92f), CircleShape)
        ) {
            Icon(
                if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Wishlist",
                tint = heartColor,
                modifier = Modifier.size(22.dp)
            )
        }

        // ── STICKY BOTTOM BAR — outside scroll, always at bottom ─────────
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .zIndex(10f),
            color = Color.White,
            shadowElevation = 16.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Total Price", fontSize = 12.sp, color = TextSecondaryLight)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "₹${product.finalPrice.toInt()}",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryLight
                        )
                        if (product.discountPercentage > 0) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "₹${product.regularPrice.toInt()}",
                                fontSize = 13.sp,
                                color = TextSecondaryLight,
                                textDecoration = TextDecoration.LineThrough
                            )
                        }
                    }
                }

                Button(
                    onClick = { 
                        addedToCart = true 
                        onAddToCart(
                            product, 
                            1, 
                            sizes.getOrElse(selectedSizeIdx) { "M" }, 
                            colors.getOrElse(selectedColorIdx) { "#000000" }
                        )
                    },
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (addedToCart) Color(0xFF4CAF50) else ChipSelected
                    ),
                    modifier = Modifier
                        .height(50.dp)
                        .widthIn(min = 170.dp)
                ) {
                    Icon(
                        Icons.Default.ShoppingBag,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (addedToCart) "Added ✓" else "Add to Cart",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }

    // Modal Size Guide
    if (showSizeGuide) {
        ModalBottomSheet(
            onDismissRequest = { showSizeGuide = false },
            containerColor = Color.White
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text("Size Guide", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
                Spacer(Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFFEEEEEE)).padding(12.dp)) {
                    Text("Size", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("Chest (in)", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                    Text("Length (in)", modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                }
                val demoSizes = listOf(
                    Triple("S", "38", "27"),
                    Triple("M", "40", "28"),
                    Triple("L", "42", "29"),
                    Triple("XL", "44", "30"),
                    Triple("XXL", "46", "31")
                )
                demoSizes.forEach { (size, chest, length) ->
                    HorizontalDivider(color = Color(0xFFEEEEEE))
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(size, modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Text(chest, modifier = Modifier.weight(1f))
                        Text(length, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

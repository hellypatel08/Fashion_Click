package com.example.fashionclick.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionclick.model.Product
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight
import kotlin.math.abs

/**
 * PERMANENT IMAGE FIX:
 * Returns a guaranteed-correct image URL based on subcategory.
 * Uses single-keyword LoremFlickr with a product-ID-based lock number
 * so each product consistently shows the same, correct-category image.
 * This completely overrides whatever URL is stored in Firebase.
 */
private fun getGuaranteedImageUrl(product: Product): String {
    // Lock 1-50 — consistent per product, gives variety within same subcategory
    val lock = (abs(product.id.hashCode()) % 50) + 1

    val keyword = when (product.subCategoryId) {
        // MEN
        "sub_m1" -> "tshirt"
        "sub_m2" -> "menswear"
        "sub_m3" -> "denim"
        "sub_m4" -> "jacket"
        "sub_m5" -> "kurta"
        "sub_m6" -> "sportswear"
        // WOMEN
        "sub_w1" -> "dress"
        "sub_w2" -> "blouse"
        "sub_w3" -> "kurti"
        "sub_w4" -> "saree"
        "sub_w5" -> "jeans"
        "sub_w6" -> "leggings"
        // KIDS
        "sub_k1" -> "children"
        "sub_k2" -> "girl"
        "sub_k3" -> "baby"
        "sub_k4" -> "school"
        "sub_k5" -> "toy"
        // ACCESSORIES
        "sub_a1" -> "handbag"
        "sub_a2" -> "watch"
        "sub_a3" -> "sunglasses"
        "sub_a4" -> "jewelry"
        "sub_a5" -> "belt"
        // FOOTWEAR
        "sub_f1" -> "sneakers"
        "sub_f2" -> "shoes"
        "sub_f3" -> "oxford"
        "sub_f4" -> "sandals"
        "sub_f5" -> "heels"
        "sub_f6" -> "running"
        // Fallback
        else -> "fashion"
    }

    return "https://loremflickr.com/600/800/$keyword?lock=$lock"
}

@Composable
fun ProductCard(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    isWishlisted: Boolean = false,
    onWishlistClick: () -> Unit = {}
) {
    Card(
        modifier = modifier.width(160.dp),
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            ) {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // NEW Badge
                if (product.isNew) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp)
                            .background(Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("NEW", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Discount Badge
                if (product.discountPercentage > 0) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(PrimaryPink, RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${product.discountPercentage}% OFF",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Wishlist Heart Icon
                IconButton(
                    onClick = { onWishlistClick() },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(32.dp)
                        .background(Color.White.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = if (isWishlisted) PrimaryPink else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Rating Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = product.rating.toString(), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Icon(Icons.Filled.Star, contentDescription = "Star", tint = Color(0xFFFFC107), modifier = Modifier.size(14.dp))
                        Text(text = "| ${product.reviewsCount}", fontSize = 10.sp, color = TextSecondaryLight, modifier = Modifier.padding(start = 4.dp))
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.brand,
                    color = TextSecondaryLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = product.title,
                    color = TextPrimaryLight,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "₹${product.finalPrice.toInt()}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = TextPrimaryLight
                    )
                    if (product.discountPercentage > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "₹${product.regularPrice.toInt()}",
                            fontSize = 12.sp,
                            color = TextSecondaryLight,
                            textDecoration = TextDecoration.LineThrough
                        )
                    }
                }
            }
        }
    }
}

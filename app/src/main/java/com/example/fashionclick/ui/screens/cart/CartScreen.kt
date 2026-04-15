package com.example.fashionclick.ui.screens.cart

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionclick.model.Product
import com.example.fashionclick.ui.theme.*
import com.example.fashionclick.viewmodel.HomeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onProductClick: (String) -> Unit = {},
    onCheckout: () -> Unit = {}
) {
    val items by viewModel.cartItems.collectAsState()

    val subtotal = items.sumOf { it.totalItemPrice }
    val deliveryFee = if (subtotal > 0 && subtotal < 5000) 150.0 else 0.0

    // ── Coupon state ───────────────────────────────────────────────
    var couponCode by remember { mutableStateOf("") }
    var appliedCoupon by remember { mutableStateOf("") }
    var couponDiscount by remember { mutableStateOf(0.0) }
    var couponError by remember { mutableStateOf("") }
    var couponSuccess by remember { mutableStateOf("") }

    fun applyCoupon() {
        couponError = ""; couponSuccess = ""
        val discount = when (couponCode.trim().uppercase()) {
            "FIRST20"  -> subtotal * 0.20
            "FC50"     -> 50.0
            "SAVE100"  -> 100.0
            "FASHION15"-> subtotal * 0.15
            else       -> -1.0
        }
        if (discount < 0) {
            couponError = "Invalid coupon code. Try FIRST20, FC50, SAVE100"
            couponDiscount = 0.0; appliedCoupon = ""
        } else {
            couponDiscount = minOf(discount, subtotal)
            appliedCoupon = couponCode.trim().uppercase()
            couponSuccess = "Coupon applied! You save ₹${couponDiscount.toInt()}"
        }
    }

    val total = subtotal + deliveryFee - couponDiscount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
    ) {
        // ── App Bar ────────────────────────────────────────────────
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "My Cart",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimaryLight
                )
                if (items.isNotEmpty()) {
                    Text(
                        text = "${items.size} item${if (items.size > 1) "s" else ""}",
                        fontSize = 13.sp,
                        color = TextSecondaryLight
                    )
                }
            }
        }

        if (items.isEmpty()) {
            // ── Empty State ────────────────────────────────────────
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 40.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(PrimaryPink.copy(alpha = 0.08f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = PrimaryPink.copy(alpha = 0.4f),
                            modifier = Modifier.size(60.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "Your Cart is Empty",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryLight
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Add items to it now.",
                        fontSize = 14.sp,
                        color = TextSecondaryLight
                    )
                }
            }
        } else {
            // ── Cart Items List ────────────────────────────────────
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(items, key = { _, it -> "${it.product.id}_${it.size}_${it.colorHex}" }) { _, cartItem ->
                    val dismissState = rememberSwipeToDismissBoxState(
                        confirmValueChange = { value ->
                            if (value == SwipeToDismissBoxValue.EndToStart) {
                                viewModel.removeFromCart(cartItem.product.id, cartItem.size, cartItem.colorHex)
                                true
                            } else false
                        }
                    )
                    SwipeToDismissBox(
                        state = dismissState,
                        enableDismissFromStartToEnd = false,
                        backgroundContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFFFEBEE)),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(end = 24.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Delete",
                                        tint = Color(0xFFC62828),
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Remove", fontSize = 12.sp, color = Color(0xFFC62828), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    ) {
                        CartItemCard(
                            product = cartItem.product,
                            quantity = cartItem.quantity,
                            size = cartItem.size,
                            colorHex = cartItem.colorHex,
                            onIncrease = { viewModel.incrementQuantity(cartItem.product.id, cartItem.size, cartItem.colorHex) },
                            onDecrease = { viewModel.decrementQuantity(cartItem.product.id, cartItem.size, cartItem.colorHex) },
                            onRemove = { viewModel.removeFromCart(cartItem.product.id, cartItem.size, cartItem.colorHex) },
                            onClick = { onProductClick(cartItem.product.id) },
                            onMoveToWishlist = {
                                viewModel.toggleWishlist(cartItem.product)
                                viewModel.removeFromCart(cartItem.product.id, cartItem.size, cartItem.colorHex)
                            }
                        )
                    }
                }

                // ── Coupon Section ─────────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.LocalOffer,
                                    contentDescription = null,
                                    tint = CouponGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Apply Coupon",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimaryLight
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = couponCode,
                                    onValueChange = {
                                        couponCode = it.uppercase()
                                        couponError = ""; couponSuccess = ""
                                        if (appliedCoupon.isNotEmpty() && it.uppercase() != appliedCoupon) {
                                            couponDiscount = 0.0; appliedCoupon = ""
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    placeholder = { Text("Enter coupon code", fontSize = 13.sp) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(10.dp),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.Characters,
                                        imeAction = ImeAction.Done
                                    ),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CouponGreen,
                                        unfocusedBorderColor = Color.LightGray.copy(0.6f)
                                    )
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Button(
                                    onClick = { applyCoupon() },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CouponGreen),
                                    enabled = couponCode.isNotBlank()
                                ) {
                                    Text("Apply", fontWeight = FontWeight.Bold)
                                }
                            }
                            if (couponError.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(couponError, fontSize = 12.sp, color = ErrorRed)
                            }
                            if (couponSuccess.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(couponSuccess, fontSize = 12.sp, color = CouponGreen, fontWeight = FontWeight.SemiBold)
                            }
                            // Hint chips
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("FIRST20", "FC50", "SAVE100").forEach { hint ->
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = CouponGreen.copy(alpha = 0.08f),
                                        modifier = Modifier.clickable { couponCode = hint }
                                    ) {
                                        Text(
                                            hint,
                                            fontSize = 11.sp,
                                            color = CouponGreen,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // ── Order Summary ──────────────────────────────────
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "Price Details",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                            SummaryRow("Subtotal (${items.size} items)", "₹${subtotal.toInt()}")
                            Spacer(modifier = Modifier.height(8.dp))
                            SummaryRow(
                                "Delivery Charges",
                                if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}",
                                color = if (deliveryFee == 0.0) SuccessGreen else TextPrimaryLight
                            )
                            if (couponDiscount > 0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                SummaryRow("Coupon ($appliedCoupon)", "-₹${couponDiscount.toInt()}", color = CouponGreen)
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = CardBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total Amount", fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
                                Text("₹${total.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryPink)
                            }
                            if (couponDiscount > 0 || deliveryFee == 0.0) {
                                Spacer(modifier = Modifier.height(8.dp))
                                val savings = couponDiscount + (if (deliveryFee == 0.0 && subtotal >= 5000) 150.0 else 0.0)
                                if (savings > 0) {
                                    Text(
                                        "🎉 You're saving ₹${savings.toInt()} on this order!",
                                        fontSize = 12.sp,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Free delivery nudge ────────────────────────────
                if (deliveryFee > 0) {
                    item {
                        val needed = 5000 - subtotal
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color(0xFFFF8F00), modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Add ₹${needed.toInt()} more for FREE delivery!",
                                    fontSize = 13.sp,
                                    color = Color(0xFF5D4037),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }
            }

            // ── Bottom Checkout Bar ────────────────────────────────
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                shadowElevation = 16.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total", fontSize = 12.sp, color = TextSecondaryLight)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "₹${total.toInt()}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimaryLight
                                )
                                if (couponDiscount > 0) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "₹${(subtotal + deliveryFee).toInt()}",
                                        fontSize = 14.sp,
                                        color = TextSecondaryLight,
                                        style = androidx.compose.ui.text.TextStyle(
                                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                        )
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onCheckout,
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                            modifier = Modifier.height(52.dp).widthIn(min = 170.dp)
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Place Order",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryRow(title: String, value: String, color: Color = TextPrimaryLight) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title, fontSize = 14.sp, color = TextSecondaryLight)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = color)
    }
}

@Composable
fun CartItemCard(
    product: Product,
    quantity: Int,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit,
    onClick: () -> Unit,
    onMoveToWishlist: () -> Unit = {},
    size: String,
    colorHex: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Product Image
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.brand,
                                fontSize = 12.sp,
                                color = PrimaryPink,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = product.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimaryLight,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Remove",
                                tint = Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Size & Color row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFF0F0F0)
                        ) {
                            Text(
                                "Size: $size",
                                fontSize = 11.sp,
                                color = TextSecondaryLight,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        val parsedColor = try {
                            androidx.compose.ui.graphics.Color(android.graphics.Color.parseColor(colorHex))
                        } catch (e: Exception) { Color.Gray }
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(parsedColor)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "₹${product.finalPrice.toInt()}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextPrimaryLight
                            )
                            if (product.discountPercentage > 0) {
                                Text(
                                    "₹${product.regularPrice.toInt()}",
                                    fontSize = 11.sp,
                                    color = TextSecondaryLight,
                                    style = androidx.compose.ui.text.TextStyle(
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                    )
                                )
                            }
                        }

                        // Quantity Controls
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(20.dp))
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(if (quantity == 1) Color(0xFFEEEEEE) else Color.White)
                                    .clickable { onDecrease() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = TextPrimaryLight, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = "$quantity",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(PrimaryPink)
                                    .clickable { onIncrease() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.White, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }

            // Move to Wishlist row
            HorizontalDivider(color = CardBorder, thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onMoveToWishlist() }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.FavoriteBorder,
                    contentDescription = "Wishlist",
                    tint = PrimaryPink,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    "Move to Wishlist",
                    fontSize = 13.sp,
                    color = PrimaryPink,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

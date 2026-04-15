package com.example.fashionclick.ui.screens.checkout

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionclick.model.Address
import com.example.fashionclick.ui.theme.*
import com.example.fashionclick.viewmodel.HomeViewModel

// ── Payment method model ───────────────────────────────────────────
private enum class PaymentMethod { COD, UPI, CARD }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val addresses by viewModel.addresses.collectAsState()

    // ── Stepper state ──────────────────────────────────────────────
    var currentStep by remember { mutableIntStateOf(0) }
    // 0 = Address, 1 = Summary, 2 = Payment

    // ── Address step ───────────────────────────────────────────────
    var selectedAddress by remember { mutableStateOf<Address?>(addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()) }

    LaunchedEffect(addresses) {
        if (selectedAddress == null) {
            selectedAddress = addresses.firstOrNull { it.isDefault } ?: addresses.firstOrNull()
        }
    }

    // ── Payment step ───────────────────────────────────────────────
    var selectedPayment by remember { mutableStateOf(PaymentMethod.COD) }
    var upiId by remember { mutableStateOf("") }
    var isPlacingOrder by remember { mutableStateOf(false) }

    val subtotal = cartItems.sumOf { it.totalItemPrice }
    val deliveryFee = if (subtotal >= 5000) 0.0 else 150.0
    val total = subtotal + deliveryFee

    val steps = listOf("Address", "Summary", "Payment")

    Scaffold(
        topBar = {
            Surface(color = Color.White, shadowElevation = 2.dp) {
                Column {
                    // Back + title
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (currentStep > 0) currentStep-- else onBack()
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Text(
                            "Checkout",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextPrimaryLight
                        )
                    }
                    // Step indicator
                    CheckoutStepper(steps = steps, currentStep = currentStep)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SurfaceLight)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (currentStep) {
                    // ── STEP 0: Address ────────────────────────────────────
                    0 -> {
                        item {
                            Text(
                                "Select Delivery Address",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        if (addresses.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Default.LocationOff,
                                            contentDescription = null,
                                            tint = Color.LightGray,
                                            modifier = Modifier.size(48.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            "No saved addresses",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = TextPrimaryLight
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            "Go to Profile → Saved Addresses to add one",
                                            fontSize = 13.sp,
                                            color = TextSecondaryLight
                                        )
                                    }
                                }
                            }
                        } else {
                            items(addresses) { address ->
                                AddressCard(
                                    address = address,
                                    isSelected = selectedAddress?.id == address.id,
                                    onClick = { selectedAddress = address }
                                )
                            }
                        }
                    }

                    // ── STEP 1: Order Summary ──────────────────────────────
                    1 -> {
                        item {
                            Text(
                                "Order Summary",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        items(cartItems) { cartItem ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = cartItem.product.imageUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(70.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            cartItem.product.brand,
                                            fontSize = 11.sp,
                                            color = PrimaryPink,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            cartItem.product.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimaryLight,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "Size: ${cartItem.size}  •  Qty: ${cartItem.quantity}",
                                            fontSize = 12.sp,
                                            color = TextSecondaryLight
                                        )
                                    }
                                    Text(
                                        "₹${cartItem.totalItemPrice.toInt()}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = TextPrimaryLight
                                    )
                                }
                            }
                        }
                        // Price breakdown
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Price Details", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    PriceRow("Subtotal", "₹${subtotal.toInt()}")
                                    Spacer(modifier = Modifier.height(6.dp))
                                    PriceRow(
                                        "Delivery",
                                        if (deliveryFee == 0.0) "FREE" else "₹${deliveryFee.toInt()}",
                                        valueColor = if (deliveryFee == 0.0) SuccessGreen else TextPrimaryLight
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = CardBorder)
                                    PriceRow("Total", "₹${total.toInt()}", bold = true)
                                }
                            }
                        }
                        // Delivery address summary
                        selectedAddress?.let { addr ->
                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = StatusDelivered, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text("Delivering to", fontSize = 12.sp, color = StatusDelivered, fontWeight = FontWeight.Bold)
                                            Text("${addr.fullName}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
                                            Text("${addr.addressLine1}, ${addr.city} - ${addr.pincode}", fontSize = 13.sp, color = TextSecondaryLight)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // ── STEP 2: Payment ────────────────────────────────────
                    2 -> {
                        item {
                            Text(
                                "Select Payment Method",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryLight,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        item {
                            PaymentOptionCard(
                                icon = Icons.Default.Money,
                                title = "Cash on Delivery",
                                subtitle = "Pay when your order arrives",
                                isSelected = selectedPayment == PaymentMethod.COD,
                                onClick = { selectedPayment = PaymentMethod.COD }
                            )
                        }
                        item {
                            PaymentOptionCard(
                                icon = Icons.Default.PhoneAndroid,
                                title = "UPI",
                                subtitle = "GPay, PhonePe, Paytm & more",
                                isSelected = selectedPayment == PaymentMethod.UPI,
                                onClick = { selectedPayment = PaymentMethod.UPI }
                            ) {
                                if (selectedPayment == PaymentMethod.UPI) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    OutlinedTextField(
                                        value = upiId,
                                        onValueChange = { upiId = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("Enter UPI ID (e.g. name@upi)") },
                                        shape = RoundedCornerShape(10.dp),
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = PrimaryPink
                                        )
                                    )
                                }
                            }
                        }
                        item {
                            PaymentOptionCard(
                                icon = Icons.Default.CreditCard,
                                title = "Credit / Debit Card",
                                subtitle = "All major cards accepted",
                                isSelected = selectedPayment == PaymentMethod.CARD,
                                onClick = { selectedPayment = PaymentMethod.CARD }
                            )
                        }
                        // Total summary
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Amount to Pay", fontSize = 15.sp, color = TextSecondaryLight)
                                    Text("₹${total.toInt()}", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryPink)
                                }
                            }
                        }
                    }
                }
            }

            // ── Sticky bottom action button ────────────────────────
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = Color.White,
                shadowElevation = 12.dp
            ) {
                Button(
                    onClick = {
                        when (currentStep) {
                            0 -> { if (selectedAddress != null || addresses.isEmpty()) currentStep = 1 }
                            1 -> currentStep = 2
                            2 -> {
                                isPlacingOrder = true
                                viewModel.placeOrder(cartItems, selectedAddress) { success ->
                                    isPlacingOrder = false
                                    if (success) onOrderPlaced()
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
                    enabled = !isPlacingOrder && !(currentStep == 0 && addresses.isEmpty())
                ) {
                    if (isPlacingOrder) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = when (currentStep) {
                                0 -> "Continue to Order Summary"
                                1 -> "Continue to Payment"
                                else -> "Place Order  •  ₹${total.toInt()}"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ── Sub-composables ────────────────────────────────────────────────

@Composable
private fun CheckoutStepper(steps: List<String>, currentStep: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val isDone = index < currentStep
            val isActive = index == currentStep
            val dotColor by animateColorAsState(
                targetValue = when {
                    isDone || isActive -> PrimaryPink
                    else -> Color(0xFFDDDDDD)
                },
                animationSpec = tween(300),
                label = "stepDot"
            )
            val textColor = if (isDone || isActive) PrimaryPink else Color.Gray

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(dotColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    } else {
                        Text("${index + 1}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(label, fontSize = 10.sp, color = textColor, fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal)
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .padding(bottom = 14.dp)
                        .background(if (isDone) PrimaryPink else Color(0xFFDDDDDD))
                )
            }
        }
    }
}

@Composable
private fun AddressCard(
    address: Address,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) PrimaryPink else Color.LightGray.copy(alpha = 0.5f),
        animationSpec = tween(200),
        label = "addrBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) PrimaryPink.copy(alpha = 0.04f) else Color.White,
        label = "addrBg"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = PrimaryPink),
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(address.fullName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(shape = RoundedCornerShape(4.dp), color = PrimaryPink.copy(alpha = 0.1f)) {
                        Text(
                            address.type,
                            fontSize = 10.sp,
                            color = PrimaryPink,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (address.isDefault) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(shape = RoundedCornerShape(4.dp), color = SuccessGreen.copy(alpha = 0.1f)) {
                            Text(
                                "Default",
                                fontSize = 10.sp,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("${address.addressLine1}, ${address.addressLine2}".trimEnd(',', ' '), fontSize = 13.sp, color = TextSecondaryLight)
                Text("${address.city}, ${address.state} - ${address.pincode}", fontSize = 13.sp, color = TextSecondaryLight)
                Text("📞 ${address.phone}", fontSize = 12.sp, color = TextSecondaryLight, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun PaymentOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    extraContent: @Composable ColumnScope.() -> Unit = {}
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) PrimaryPink else Color.LightGray.copy(0.5f),
        label = "payBorder"
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PrimaryPink.copy(0.04f) else Color.White
        ),
        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (isSelected) PrimaryPink.copy(0.12f) else Color(0xFFF5F5F5),
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = if (isSelected) PrimaryPink else TextSecondaryLight, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
                    Text(subtitle, fontSize = 12.sp, color = TextSecondaryLight)
                }
                RadioButton(
                    selected = isSelected,
                    onClick = onClick,
                    colors = RadioButtonDefaults.colors(selectedColor = PrimaryPink)
                )
            }
            extraContent()
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, bold: Boolean = false, valueColor: Color = TextPrimaryLight) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 14.sp, color = TextSecondaryLight, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontSize = 14.sp, fontWeight = if (bold) FontWeight.ExtraBold else FontWeight.SemiBold, color = valueColor)
    }
}

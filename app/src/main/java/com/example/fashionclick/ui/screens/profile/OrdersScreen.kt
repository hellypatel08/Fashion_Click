package com.example.fashionclick.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.fashionclick.model.Order
import com.example.fashionclick.ui.theme.*
import com.example.fashionclick.viewmodel.ProfileViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrdersScreen(
    onBack: () -> Unit,
    viewModel: ProfileViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
) {
    val orders by viewModel.orders.collectAsState()

    // Filter tabs
    val tabs = listOf("All", "Processing", "Shipped", "Delivered", "Cancelled")
    var selectedTab by remember { mutableStateOf("All") }

    val filtered = if (selectedTab == "All") orders
    else orders.filter { it.status.equals(selectedTab, ignoreCase = true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("My Orders", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
                        if (orders.isNotEmpty()) {
                            Text("${orders.size} order${if (orders.size > 1) "s" else ""}", fontSize = 12.sp, color = TextSecondaryLight)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SurfaceLight)
        ) {
            // ── Status filter tabs ─────────────────────────────────
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { tab ->
                    val isSelected = selectedTab == tab
                    val tabCount = if (tab == "All") orders.size
                    else orders.count { it.status.equals(tab, ignoreCase = true) }

                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedTab = tab },
                        label = {
                            Text(
                                if (tabCount > 0) "$tab ($tabCount)" else tab,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryPink,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = Color.LightGray.copy(0.5f),
                            selectedBorderColor = PrimaryPink
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
            HorizontalDivider(color = CardBorder)

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(PrimaryPink.copy(alpha = 0.08f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = PrimaryPink.copy(0.35f), modifier = Modifier.size(50.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            if (selectedTab == "All") "No orders yet" else "No $selectedTab orders",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimaryLight
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Start shopping to see your orders here.", fontSize = 14.sp, color = TextSecondaryLight)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filtered, key = { it.id }) { order ->
                        OrderCard(order = order)
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderCard(order: Order) {
    val sdf = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    val dateStr = sdf.format(Date(order.orderDate))

    val (statusColor, statusBg, statusIcon) = when (order.status.lowercase()) {
        "processing"      -> Triple(StatusProcessing, Color(0xFFFFF8E1), Icons.Default.HourglassTop)
        "shipped"         -> Triple(StatusShipped, Color(0xFFE3F2FD), Icons.Default.LocalShipping)
        "out for delivery"-> Triple(StatusOutForDel, Color(0xFFF3E5F5), Icons.Default.DeliveryDining)
        "delivered"       -> Triple(StatusDelivered, Color(0xFFE8F5E9), Icons.Default.CheckCircle)
        "cancelled"       -> Triple(StatusCancelled, Color(0xFFFFEBEE), Icons.Default.Cancel)
        else              -> Triple(Color.Gray, Color(0xFFF5F5F5), Icons.Default.Info)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column {
            // ── Header: Order ID + date + status ──────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "Order #${order.id.take(8).uppercase()}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextPrimaryLight
                    )
                    Text(dateStr, fontSize = 12.sp, color = TextSecondaryLight)
                }
                // Status chip
                Row(
                    modifier = Modifier
                        .background(statusBg, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(statusIcon, contentDescription = null, tint = statusColor, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(order.status, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = statusColor)
                }
            }

            HorizontalDivider(color = CardBorder)

            // ── Product images strip ───────────────────────────────
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(order.products.take(4)) { op ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box {
                            AsyncImage(
                                model = op.imageUrl,
                                contentDescription = op.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, CardBorder, RoundedCornerShape(10.dp))
                            )
                            if (op.quantity > 1) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp)
                                        .background(PrimaryPink, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("×${op.quantity}", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            op.title,
                            fontSize = 10.sp,
                            color = TextSecondaryLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 64.dp)
                        )
                    }
                }
                // Overflow indicator
                if (order.products.size > 4) {
                    item {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFFF5F5F5), RoundedCornerShape(10.dp))
                                .border(1.dp, CardBorder, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+${order.products.size - 4}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextSecondaryLight)
                        }
                    }
                }
            }

            HorizontalDivider(color = CardBorder)

            // ── Order tracking steps bar ───────────────────────────
            OrderTrackingBar(status = order.status)

            HorizontalDivider(color = CardBorder)

            // ── Footer: total + delivery ───────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Order Total", fontSize = 12.sp, color = TextSecondaryLight)
                    Text("₹${order.total.toInt()}", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextPrimaryLight)
                }
                if (order.deliveryAddress.isNotEmpty()) {
                    Column(horizontalAlignment = Alignment.End, modifier = Modifier.widthIn(max = 180.dp)) {
                        Text("Delivery to", fontSize = 11.sp, color = TextSecondaryLight)
                        Text(
                            order.deliveryAddress,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimaryLight,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderTrackingBar(status: String) {
    val steps = listOf("Processing", "Shipped", "Out for Delivery", "Delivered")
    val stepColors = listOf(StatusProcessing, StatusShipped, StatusOutForDel, StatusDelivered)

    val currentStepIndex = when (status.lowercase()) {
        "processing"       -> 0
        "shipped"          -> 1
        "out for delivery" -> 2
        "delivered"        -> 3
        else               -> -1  // Cancelled or unknown
    }

    if (currentStepIndex < 0) return  // Don't show for cancelled orders

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, stepLabel ->
            val isDone = index <= currentStepIndex
            val stepColor = if (isDone) stepColors[index] else Color(0xFFDDDDDD)

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(stepColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stepLabel.split(" ").last(),  // Short label: "Processing" → "Processing", "Out for Delivery" → "Delivery"
                    fontSize = 9.sp,
                    color = if (isDone) stepColor else Color.LightGray,
                    fontWeight = if (index == currentStepIndex) FontWeight.Bold else FontWeight.Normal
                )
            }
            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .background(if (index < currentStepIndex) stepColors[index + 1] else Color(0xFFDDDDDD))
                )
            }
        }
    }
}

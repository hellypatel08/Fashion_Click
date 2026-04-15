package com.example.fashionclick.ui.screens.checkout

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionclick.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun OrderSuccessScreen(
    orderId: String = "",
    orderTotal: String = "",
    onTrackOrder: () -> Unit,
    onContinueShopping: () -> Unit
) {
    // Pulsing checkmark animation
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    // Pop-in animation on first compose
    var visible by remember { mutableStateOf(false) }
    val checkScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "checkPop"
    )
    LaunchedEffect(Unit) { visible = true }

    // Estimated delivery: 5–7 days from now
    val sdf = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, 5)
    val minDate = sdf.format(cal.time)
    cal.add(Calendar.DAY_OF_YEAR, 2)
    val maxDate = sdf.format(cal.time)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFF0F5), Color(0xFFFAFAFA), Color.White)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
        ) {
            // ── Animated success circle ────────────────────────────
            Box(
                modifier = Modifier
                    .scale(checkScale * pulse)
                    .size(140.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(SuccessGreen.copy(alpha = 0.3f), SuccessGreen.copy(alpha = 0.05f))
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(SuccessGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Success",
                        tint = Color.White,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                "Order Placed! 🎉",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimaryLight
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Your order has been confirmed.\nGet ready to look amazing!",
                fontSize = 15.sp,
                color = TextSecondaryLight,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Info cards ────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Delivery date row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(SuccessGreen.copy(alpha = 0.1f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.LocalShipping, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Estimated Delivery", fontSize = 12.sp, color = TextSecondaryLight)
                            Text("$minDate – $maxDate", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                        }
                    }

                    if (orderId.isNotEmpty() || orderTotal.isNotEmpty()) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = Color(0xFFF0F0F0))
                    }

                    // Order ID row
                    if (orderId.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Order ID", fontSize = 13.sp, color = TextSecondaryLight)
                            Text(
                                "#${orderId.take(8).uppercase()}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimaryLight
                            )
                        }
                    }

                    // Total row
                    if (orderTotal.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Amount Paid", fontSize = 13.sp, color = TextSecondaryLight)
                            Text("₹$orderTotal", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryPink)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Action buttons ────────────────────────────────────
            Button(
                onClick = onTrackOrder,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink)
            ) {
                Icon(Icons.Default.LocalShipping, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Track My Order", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color.White)
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onContinueShopping,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(50.dp),
                border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryPink),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryPink)
            ) {
                Icon(Icons.Default.ShoppingBag, contentDescription = null, tint = PrimaryPink, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Continue Shopping", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
    }
}

package com.example.fashionclick.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.SurfaceLight
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportScreen(onBack: () -> Unit) {

    val faqs = listOf(
        "How do I track my order?" to "Go to Profile → My Orders to track your delivery status in real-time.",
        "Can I cancel my order?" to "You can cancel within 24 hours of placing the order from the Orders screen.",
        "What is the return policy?" to "We offer a 30-day hassle-free return policy for all products.",
        "How long does delivery take?" to "Standard delivery takes 3–7 business days. Express takes 1–2 days.",
        "How do I change my delivery address?" to "You can change the address before the order is shipped from the Orders screen.",
        "Are my payment details secure?" to "Yes! We use 256-bit SSL encryption. We never store your full card number.",
        "How do I apply a coupon code?" to "On the checkout screen, enter your coupon code in the promo field.",
        "What payment methods are accepted?" to "We accept Credit/Debit cards, UPI (GPay, PhonePe, Paytm) and Cash on Delivery."
    )

    var expandedIndex by remember { mutableStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Help & Support", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
                        Text("We're here to help", fontSize = 12.sp, color = TextSecondaryLight)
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
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(SurfaceLight),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // ── Contact Us Banner ──────────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(listOf(Color(0xFFE91E8C), Color(0xFFFF6EB4)))
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text("Need help?", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Our support team is available 24/7", fontSize = 14.sp, color = Color.White.copy(alpha = 0.9f))
                    }
                }
            }

            // ── Contact Options ────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                    Text(
                        "Contact Us",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                    )
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column {
                            ContactItem(
                                icon = Icons.AutoMirrored.Outlined.Chat,
                                title = "Live Chat",
                                subtitle = "Average response: 2 mins",
                                iconBg = Color(0xFFE8F5E9),
                                iconTint = Color(0xFF43A047)
                            )
                            HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp, modifier = Modifier.padding(start = 70.dp))
                            ContactItem(
                                icon = Icons.Outlined.Email,
                                title = "Email Us",
                                subtitle = "support@fashionclick.com",
                                iconBg = Color(0xFFE3F2FD),
                                iconTint = Color(0xFF1976D2)
                            )
                            HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp, modifier = Modifier.padding(start = 70.dp))
                            ContactItem(
                                icon = Icons.Outlined.Call,
                                title = "Call Us",
                                subtitle = "+91 98765 43210  (9AM – 9PM)",
                                iconBg = Color(0xFFFFF3E0),
                                iconTint = Color(0xFFE65100)
                            )
                        }
                    }
                }
            }

            // ── FAQs ───────────────────────────────────────────────
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        "Frequently Asked Questions",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
                    )
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            faqs.forEachIndexed { index, (question, answer) ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            expandedIndex = if (expandedIndex == index) -1 else index
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            question,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextPrimaryLight,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = if (expandedIndex == index)
                                                Icons.Outlined.KeyboardArrowUp
                                            else
                                                Icons.Outlined.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    if (expandedIndex == index) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            answer,
                                            fontSize = 13.sp,
                                            color = TextSecondaryLight,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                                if (index < faqs.lastIndex) {
                                    HorizontalDivider(
                                        color = Color(0xFFF0F0F0),
                                        thickness = 0.8.dp,
                                        modifier = Modifier.padding(horizontal = 16.dp)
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

@Composable
private fun ContactItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconBg: Color,
    iconTint: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {}
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
            Text(subtitle, fontSize = 12.sp, color = TextSecondaryLight)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
    }
}

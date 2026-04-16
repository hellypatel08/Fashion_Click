package com.example.fashionclick.ui.screens.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionclick.R
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.SurfaceLight
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("About FashionClick", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimaryLight)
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
                .padding(padding)
                .fillMaxSize()
                .background(SurfaceLight)
                .verticalScroll(scrollState)
        ) {
            // ── Hero Section ───────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A1A2E), Color(0xFFE91E8C))
                        )
                    )
                    .padding(40.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_logo),
                            contentDescription = "FashionClick Logo",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "FashionClick",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Style That Defines You",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Text(
                            "Version 1.0.0",
                            fontSize = 12.sp,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // ── Mission ────────────────────────────────────────────
            Spacer(modifier = Modifier.height(20.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Our Mission",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = PrimaryPink
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        "FashionClick brings the best of fashion from top brands directly to you. " +
                        "We believe great style should be accessible, affordable, and effortless. " +
                        "From trendy streetwear to timeless classics — we've got you covered.",
                        fontSize = 14.sp,
                        color = TextSecondaryLight,
                        lineHeight = 22.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // ── Stats ──────────────────────────────────────────────
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AboutStat("10K+", "Products")
                    VerticalDivider(modifier = Modifier.height(40.dp), color = Color(0xFFEEEEEE))
                    AboutStat("500+", "Brands")
                    VerticalDivider(modifier = Modifier.height(40.dp), color = Color(0xFFEEEEEE))
                    AboutStat("50K+", "Customers")
                }
            }

            // ── Features ──────────────────────────────────────────
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    "Why Choose Us",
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
                        AboutFeatureItem(Icons.Default.LocalShipping, "Free Delivery", "On orders above ₹5,000", Color(0xFFE8F5E9), Color(0xFF43A047))
                        HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp, modifier = Modifier.padding(start = 70.dp))
                        AboutFeatureItem(Icons.Default.Refresh, "Easy Returns", "30-day hassle-free returns", Color(0xFFE3F2FD), Color(0xFF1976D2))
                        HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp, modifier = Modifier.padding(start = 70.dp))
                        AboutFeatureItem(Icons.Default.Security, "Secure Payments", "256-bit SSL encryption", Color(0xFFFFF3E0), Color(0xFFE65100))
                        HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp, modifier = Modifier.padding(start = 70.dp))
                        AboutFeatureItem(Icons.Default.SupportAgent, "24/7 Support", "Always here to help", Color(0xFFF3E5F5), Color(0xFF8E24AA))
                    }
                }
            }

            // ── App Info ──────────────────────────────────────────
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    "App Information",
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        InfoRow("App Name", "FashionClick")
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                        InfoRow("Version", "1.0.0")
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                        InfoRow("Developer", "FashionClick Team")
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                        InfoRow("Platform", "Android")
                        HorizontalDivider(color = Color(0xFFF0F0F0))
                        InfoRow("Contact", "support@fashionclick.com")
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            Text(
                "Made with ❤️ in India",
                fontSize = 13.sp,
                color = TextSecondaryLight,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AboutStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryPink)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 12.sp, color = TextSecondaryLight)
    }
}

@Composable
private fun AboutFeatureItem(icon: ImageVector, title: String, subtitle: String, iconBg: Color, iconTint: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconBg, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
            Text(subtitle, fontSize = 12.sp, color = TextSecondaryLight)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 13.sp, color = TextSecondaryLight)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
    }
}

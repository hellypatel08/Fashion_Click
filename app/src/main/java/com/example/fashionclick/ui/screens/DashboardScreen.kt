package com.example.fashionclick.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fashionclick.ui.screens.cart.CartScreen
import com.example.fashionclick.ui.screens.home.HomeScreen
import com.example.fashionclick.ui.screens.search.SearchScreen
import com.example.fashionclick.ui.theme.PrimaryPink
import com.example.fashionclick.ui.theme.TextPrimaryLight
import com.example.fashionclick.ui.theme.TextSecondaryLight
import com.example.fashionclick.viewmodel.HomeViewModel
import com.example.fashionclick.viewmodel.ProfileViewModel
import com.google.firebase.auth.FirebaseAuth

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : BottomNavItem("home", Icons.Outlined.Home, "Home")
    object Search : BottomNavItem("search", Icons.Outlined.Search, "Search")
    object Wishlist : BottomNavItem("wishlist", Icons.Outlined.FavoriteBorder, "Wishlist")
    object Cart : BottomNavItem("cart", Icons.Outlined.ShoppingCart, "Cart")
    object Profile : BottomNavItem("profile", Icons.Outlined.Person, "Profile")
}

@Composable
fun DashboardScreen(
    homeViewModel: HomeViewModel,
    profileViewModel: ProfileViewModel,
    onLogout: () -> Unit = {},
    onProductClick: (String) -> Unit = {},
    onCategoryClick: (String) -> Unit = {},
    onBrandClick: (String) -> Unit = {},
    onNavigateToOrders: () -> Unit = {},
    onNavigateToWishlist: () -> Unit = {},
    onNavigateToAddresses: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    onNavigateToCheckout: () -> Unit = {},
    onNavigateToReviews: () -> Unit = {},
    onNavigateToPayments: () -> Unit = {},
    onNavigateToHelp: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {}
) {
    // rememberSaveable persists across Compose Navigation recomposition (remember resets)
    var selectedRoute by rememberSaveable { mutableStateOf(BottomNavItem.Home.route) }
    // val recomputed on every recomposition — valid in a function (get() is class-only)
    val selectedItem: BottomNavItem = when (selectedRoute) {
        BottomNavItem.Search.route   -> BottomNavItem.Search
        BottomNavItem.Wishlist.route -> BottomNavItem.Wishlist
        BottomNavItem.Cart.route     -> BottomNavItem.Cart
        BottomNavItem.Profile.route  -> BottomNavItem.Profile
        else                         -> BottomNavItem.Home
    }

    val cartItems by homeViewModel.cartItems.collectAsState()
    val cartCount = cartItems.size
    val wishlistItems by homeViewModel.wishlistItems.collectAsState()
    val wishlistCount = wishlistItems.size

    val items = listOf(
        BottomNavItem.Home,
        BottomNavItem.Search,
        BottomNavItem.Wishlist,
        BottomNavItem.Cart,
        BottomNavItem.Profile
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                contentColor = PrimaryPink,
                tonalElevation = 8.dp
            ) {
                items.forEach { item ->
                    val badgeCount = when (item) {
                        BottomNavItem.Cart -> cartCount
                        BottomNavItem.Wishlist -> wishlistCount
                        else -> 0
                    }
                    val isSelected = selectedItem == item
                    // Subtle scale animation on selection
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.15f else 1f,
                        animationSpec = tween(200),
                        label = "navScale"
                    )
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedRoute = item.route },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (badgeCount > 0) {
                                        Badge(
                                            containerColor = PrimaryPink,
                                            contentColor = Color.White
                                        ) {
                                            Text(
                                                text = if (badgeCount > 99) "99+" else "$badgeCount",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    item.icon,
                                    contentDescription = item.label,
                                    modifier = Modifier.scale(scale)
                                )
                            }
                        },
                        label = {
                            Text(
                                item.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryPink,
                            selectedTextColor = PrimaryPink,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = PrimaryPink.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when (selectedItem) {
                BottomNavItem.Home -> HomeScreen(
                    viewModel = homeViewModel,
                    onProductClick = onProductClick,
                    onWishlistClick = { selectedRoute = BottomNavItem.Wishlist.route },
                    onCategoryClick = onCategoryClick
                )
                BottomNavItem.Search -> SearchScreen(
                    viewModel = homeViewModel,
                    onProductClick = onProductClick,
                    onCategoryClick = onCategoryClick,
                    onBrandClick = onBrandClick
                )
                BottomNavItem.Wishlist -> com.example.fashionclick.ui.screens.wishlist.WishlistScreen(
                    viewModel = homeViewModel,
                    onProductClick = onProductClick
                )
                BottomNavItem.Cart -> CartScreen(
                    viewModel = homeViewModel,
                    onProductClick = onProductClick,
                    onCheckout = onNavigateToCheckout
                )
                BottomNavItem.Profile -> ProfileScreen(
                    viewModel = profileViewModel,
                    onLogout = onLogout,
                    onNavigateToOrders = onNavigateToOrders,
                    onNavigateToWishlist = onNavigateToWishlist,
                    onNavigateToAddresses = onNavigateToAddresses,
                    onNavigateToNotifications = onNavigateToNotifications,
                    onNavigateToReviews = onNavigateToReviews,
                    onNavigateToPayments = onNavigateToPayments,
                    onNavigateToHelp = onNavigateToHelp,
                    onNavigateToAbout = onNavigateToAbout
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToWishlist: () -> Unit,
    onNavigateToAddresses: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToReviews: () -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onNavigateToAbout: () -> Unit
) {
    val user = remember { FirebaseAuth.getInstance().currentUser }
    val userName = user?.displayName?.takeIf { it.isNotBlank() } ?: "Fashion Enthusiast"
    val userEmail = user?.email ?: "user@fashionclick.com"
    val initials = userName.split(" ").mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")
    val scrollState = rememberScrollState()

    val orders by viewModel.orders.collectAsState()
    val wishlistCount by viewModel.wishlistCount.collectAsState()

    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) {
                    Text("Logout", color = PrimaryPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(scrollState)
    ) {
        // ── Gradient Header ──────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFFE91E8C), Color(0xFFFF6EB4))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                        .border(2.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials.ifEmpty { "FC" },
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(userName, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(modifier = Modifier.height(2.dp))
                Text(userEmail, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
            }
        }

        // ── Stats Row ────────────────────────────────────────────
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .offset(y = (-22).dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileStat(orders.size.toString(), "Orders")
                VerticalDivider(modifier = Modifier.height(40.dp), color = Color(0xFFEEEEEE))
                ProfileStat(wishlistCount.toString(), "Wishlist")
                VerticalDivider(modifier = Modifier.height(40.dp), color = Color(0xFFEEEEEE))
                ProfileStat("0", "Reviews")
            }
        }

        // ── Menu Sections ─────────────────────────────────────────
        Spacer(modifier = Modifier.height(4.dp))

        ProfileMenuSection(title = "My Activity") {
            ProfileMenuItem(icon = Icons.Outlined.ShoppingBag, label = "My Orders", subtitle = "Track, return or buy again", onClick = onNavigateToOrders)
            ProfileMenuItem(icon = Icons.Outlined.FavoriteBorder, label = "My Wishlist", subtitle = "Items you saved", onClick = onNavigateToWishlist)
            ProfileMenuItem(icon = Icons.Outlined.Star, label = "My Reviews", subtitle = "Rate your purchases", onClick = onNavigateToReviews)
        }

        Spacer(modifier = Modifier.height(12.dp))

        ProfileMenuSection(title = "Account Settings") {
            ProfileMenuItem(icon = Icons.Outlined.LocationOn, label = "Saved Addresses", subtitle = "Manage delivery addresses", onClick = onNavigateToAddresses)
            ProfileMenuItem(icon = Icons.Outlined.CreditCard, label = "Payment Methods", subtitle = "Cards, UPI & more", onClick = onNavigateToPayments)
            ProfileMenuItem(icon = Icons.Outlined.Notifications, label = "Notifications", subtitle = "Deals, offers & alerts", onClick = onNavigateToNotifications)
        }

        Spacer(modifier = Modifier.height(12.dp))

        ProfileMenuSection(title = "Help") {
            ProfileMenuItem(icon = Icons.Outlined.HelpOutline, label = "Help & Support", subtitle = "FAQs, chat & call", onClick = onNavigateToHelp)
            ProfileMenuItem(icon = Icons.Outlined.Info, label = "About FashionClick", subtitle = "Version 1.0.0", onClick = onNavigateToAbout)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // ── Logout Button ─────────────────────────────────────────
        Button(
            onClick = { showLogoutDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(Icons.Default.Logout, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Logout", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun ProfileStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = PrimaryPink)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 12.sp, color = TextSecondaryLight)
    }
}

@Composable
fun ProfileMenuSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}

@Composable
fun ProfileMenuItem(
    icon: ImageVector,
    label: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(PrimaryPink.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = PrimaryPink, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimaryLight)
            Text(subtitle, fontSize = 12.sp, color = TextSecondaryLight)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(20.dp))
    }
    HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 0.8.dp, modifier = Modifier.padding(start = 70.dp))
}

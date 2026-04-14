package com.example.fashionclick.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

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
    onLogout: () -> Unit = {},
    onProductClick: (String) -> Unit = {},
    onCategoryClick: (String) -> Unit = {}
) {
    var selectedItem by remember { mutableStateOf<BottomNavItem>(BottomNavItem.Home) }

    LaunchedEffect(Unit) {
        if (homeViewModel.allProducts.value.isEmpty()) {
            homeViewModel.fetchData()
        }
    }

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
                    NavigationBarItem(
                        selected = selectedItem == item,
                        onClick = { selectedItem = item },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryPink,
                            selectedTextColor = PrimaryPink,
                            unselectedIconColor = Color.Gray,
                            unselectedTextColor = Color.Gray,
                            indicatorColor = PrimaryPink.copy(alpha = 0.2f)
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
                    onWishlistClick = { selectedItem = BottomNavItem.Wishlist },
                    onCategoryClick = { categoryId ->
                        onCategoryClick(categoryId)
                    }
                )
                BottomNavItem.Search -> SearchScreen(
                    viewModel = homeViewModel, 
                    onProductClick = onProductClick,
                    onCategoryClick = { categoryId ->
                        onCategoryClick(categoryId)
                    }
                )
                BottomNavItem.Wishlist -> com.example.fashionclick.ui.screens.wishlist.WishlistScreen(
                    viewModel = homeViewModel, 
                    onProductClick = onProductClick
                )
                BottomNavItem.Cart -> CartScreen(viewModel = homeViewModel, onProductClick = onProductClick)
                BottomNavItem.Profile -> ProfileScreen(onLogout)
            }
        }
    }
}

@Composable
fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "$title Screen coming soon...", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun ProfileScreen(onLogout: () -> Unit) {
    var isSeeding by remember { mutableStateOf(false) }
    var seedMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    
    val user = remember { FirebaseAuth.getInstance().currentUser }
    val userName = user?.displayName?.takeIf { it.isNotBlank() } ?: "Fashion Enthusiast"
    val userEmail = user?.email ?: "user@fashionclick.com"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBF7))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        // Avatar
        Box(
            modifier = Modifier
                .size(100.dp)
                .background(PrimaryPink.copy(alpha = 0.1f), androidx.compose.foundation.shape.CircleShape)
                .border(2.dp, PrimaryPink, androidx.compose.foundation.shape.CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(50.dp),
                tint = PrimaryPink
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // User Details
        Text(
            text = userName,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = TextPrimaryLight
        )
        Text(
            text = userEmail,
            fontSize = 14.sp,
            color = TextSecondaryLight
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        // Actions
        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryPink),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
        ) {
            Text("Logout", fontSize = 16.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(40.dp))
        HorizontalDivider(color = Color.LightGray.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(40.dp))
        
        // Developer Section
        Text(
            text = "Developer Options",
            fontSize = 12.sp,
            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
            color = Color.Gray,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (isSeeding) {
            CircularProgressIndicator(color = PrimaryPink, modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = seedMessage ?: "Fetching from DummyJSON...",
                fontSize = 12.sp,
                color = TextSecondaryLight
            )
        } else {
            OutlinedButton(
                onClick = {
                    isSeeding = true
                    seedMessage = null
                    coroutineScope.launch {
                        com.example.fashionclick.utils.DummyJsonSeeder.seedFromDummyJson(
                            onProgress = { msg -> seedMessage = msg },
                            onComplete = { success ->
                                isSeeding = false
                                seedMessage = if (success)
                                    "✅ All products loaded with real images!"
                                else
                                    "❌ Failed to load. Check internet."
                            }
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PrimaryPink)
            ) {
                Text("🌐 Load Real Products (DummyJSON)", color = PrimaryPink, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            }
        }

        seedMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                fontSize = 12.sp,
                color = if (it.contains("✅")) Color(0xFF4CAF50)
                        else if (it.contains("❌")) Color.Red
                        else TextSecondaryLight
            )
        }
    }
}

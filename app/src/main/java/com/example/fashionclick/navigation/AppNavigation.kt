package com.example.fashionclick.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fashionclick.ui.screens.DashboardScreen
import com.example.fashionclick.ui.screens.LoginScreen
import com.example.fashionclick.ui.screens.SignupScreen
import com.example.fashionclick.ui.screens.SplashScreen
import com.example.fashionclick.ui.screens.checkout.CheckoutScreen
import com.example.fashionclick.ui.screens.checkout.OrderSuccessScreen
import com.example.fashionclick.ui.screens.product.ProductDetailScreen
import com.example.fashionclick.ui.screens.profile.AddressScreen
import com.example.fashionclick.ui.screens.profile.NotificationsScreen
import com.example.fashionclick.ui.screens.profile.OrdersScreen
import com.example.fashionclick.ui.screens.profile.WishlistScreen
import com.example.fashionclick.ui.screens.profile.PaymentMethodsScreen
import com.example.fashionclick.ui.screens.profile.ReviewsScreen
import com.example.fashionclick.viewmodel.AuthState
import com.example.fashionclick.viewmodel.AuthViewModel
import com.example.fashionclick.viewmodel.HomeViewModel
import com.example.fashionclick.viewmodel.ProfileViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()
    val authState by authViewModel.authState.collectAsState()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onNavigateToLogin = {
                if (authState is AuthState.Success) {
                    navController.navigate("dashboard") {
                        popUpTo("splash") { inclusive = true }
                    }
                } else {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                }
            })
        }

        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToSignup = { navController.navigate("signup") },
                onLoginSuccess = {
                    homeViewModel.observeCart()
                    homeViewModel.observeWishlist()
                    homeViewModel.observeAddresses()
                    homeViewModel.observeOrders()
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("signup") {
            SignupScreen(
                viewModel = authViewModel,
                onNavigateToLogin = { navController.popBackStack() },
                onSignupSuccess = {
                    homeViewModel.observeCart()
                    homeViewModel.observeWishlist()
                    homeViewModel.observeAddresses()
                    homeViewModel.observeOrders()
                    navController.navigate("dashboard") {
                        popUpTo("signup") { inclusive = true }
                    }
                }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                homeViewModel = homeViewModel,
                profileViewModel = profileViewModel,
                onLogout = {
                    authViewModel.logout()
                    homeViewModel.clearUserData()
                    navController.navigate("login") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                },
                onProductClick = { productId ->
                    navController.navigate("product/$productId")
                },
                onCategoryClick = { categoryId ->
                    navController.navigate("category_products/$categoryId")
                },
                onBrandClick = { brandName ->
                    navController.navigate("brand_products/${android.net.Uri.encode(brandName)}")
                },
                onNavigateToOrders = { navController.navigate("orders") },
                onNavigateToWishlist = { navController.navigate("wishlist_page") },
                onNavigateToAddresses = { navController.navigate("addresses") },
                onNavigateToNotifications = { navController.navigate("notifications") },
                onNavigateToCheckout = { navController.navigate("checkout") },
                onNavigateToReviews = { navController.navigate("reviews") },
                onNavigateToPayments = { navController.navigate("payments") },
                onNavigateToHelp = { navController.navigate("help") },
                onNavigateToAbout = { navController.navigate("about") }
            )
        }

        // ── Checkout Flow ─────────────────────────────────────────
        composable("checkout") {
            CheckoutScreen(
                viewModel = homeViewModel,
                onBack = { navController.popBackStack() },
                onOrderPlaced = {
                    navController.navigate("order_success") {
                        // Clear checkout from back stack — user can't go back to it
                        popUpTo("checkout") { inclusive = true }
                    }
                }
            )
        }

        composable("order_success") {
            val orders by homeViewModel.orders.collectAsState()
            val lastOrder = orders.firstOrNull()
            OrderSuccessScreen(
                orderId = lastOrder?.id ?: "",
                orderTotal = lastOrder?.total?.toInt()?.toString() ?: "",
                onTrackOrder = {
                    navController.navigate("orders") {
                        popUpTo("order_success") { inclusive = true }
                    }
                },
                onContinueShopping = {
                    navController.navigate("dashboard") {
                        popUpTo("order_success") { inclusive = true }
                    }
                }
            )
        }

        // ── Profile Sub-Screens ───────────────────────────────────
        composable("orders") {
            OrdersScreen(
                onBack = { navController.popBackStack() },
                viewModel = profileViewModel
            )
        }
        composable("wishlist_page") {
            WishlistScreen(
                onBack = { navController.popBackStack() },
                homeViewModel = homeViewModel
            )
        }
        composable("addresses") {
            val addresses by profileViewModel.addresses.collectAsState()
            AddressScreen(
                addresses = addresses,
                onBack = { navController.popBackStack() },
                onAddAddress = { profileViewModel.addAddress(it) },
                onDeleteAddress = { profileViewModel.deleteAddress(it) },
                onSetDefault = { profileViewModel.setDefaultAddress(it) }
            )
        }
        composable("notifications") {
            NotificationsScreen(
                onBack = { navController.popBackStack() },
                viewModel = profileViewModel
            )
        }
        composable("reviews") {
            ReviewsScreen(
                reviews = emptyList(), // Can be hooked to a flow later
                onBack = { navController.popBackStack() }
            )
        }
        composable("payments") {
            val payments by profileViewModel.paymentMethods.collectAsState()
            PaymentMethodsScreen(
                paymentMethods = payments,
                onAddPaymentMethod = { profileViewModel.addPaymentMethod(it) },
                onDeletePaymentMethod = { profileViewModel.deletePaymentMethod(it) },
                onBack = { navController.popBackStack() }
            )
        }
        composable("help") {
            com.example.fashionclick.ui.screens.profile.HelpSupportScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("about") {
            com.example.fashionclick.ui.screens.profile.AboutScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // ── Product & Category Routing ────────────────────────────
        composable(
            route = "category_products/{parentId}",
            arguments = listOf(navArgument("parentId") { type = NavType.StringType })
        ) { backStackEntry ->
            val parentId = backStackEntry.arguments?.getString("parentId") ?: return@composable
            val categories by homeViewModel.categories.collectAsState()
            val allProducts by homeViewModel.allProducts.collectAsState()
            val wishlistItems by homeViewModel.wishlistItems.collectAsState()

            val parentCategory = categories.find { it.id == parentId }
            val subCategories = categories.filter { it.parentId == parentId }

            if (parentCategory != null) {
                if (subCategories.isNotEmpty()) {
                    com.example.fashionclick.ui.screens.category.SubCategoryScreen(
                        parentCategory = parentCategory,
                        subCategories = subCategories,
                        allProducts = allProducts,
                        onBack = { navController.popBackStack() },
                        onSubCategoryClick = { sub ->
                            navController.navigate("sub_category/${sub.id}")
                        }
                    )
                } else {
                    val categoryProducts = allProducts.filter {
                        it.categoryLabel == parentCategory.title
                    }
                    com.example.fashionclick.ui.screens.product.ProductListingScreen(
                        categoryTitle = parentCategory.title,
                        products = categoryProducts,
                        subCategories = emptyList(),
                        wishlistItems = wishlistItems,
                        onToggleWishlist = { homeViewModel.toggleWishlist(it) },
                        onProductClick = { productId -> navController.navigate("product/$productId") },
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }

        composable(
            route = "sub_category/{subCategoryId}",
            arguments = listOf(navArgument("subCategoryId") { type = NavType.StringType })
        ) { backStackEntry ->
            val subCategoryId = backStackEntry.arguments?.getString("subCategoryId") ?: return@composable
            val categories by homeViewModel.categories.collectAsState()
            val allProducts by homeViewModel.allProducts.collectAsState()
            val wishlistItems by homeViewModel.wishlistItems.collectAsState()

            val subCategory = categories.find { it.id == subCategoryId }
            val subProducts = allProducts.filter { it.subCategoryId == subCategoryId }

            com.example.fashionclick.ui.screens.product.ProductListingScreen(
                categoryTitle = subCategory?.title ?: "",
                products = subProducts,
                subCategories = emptyList(),
                wishlistItems = wishlistItems,
                onToggleWishlist = { homeViewModel.toggleWishlist(it) },
                onProductClick = { productId -> navController.navigate("product/$productId") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "brand_products/{brandName}",
            arguments = listOf(navArgument("brandName") { type = NavType.StringType })
        ) { backStackEntry ->
            val brandName = backStackEntry.arguments?.getString("brandName") ?: return@composable
            val allProducts by homeViewModel.allProducts.collectAsState()
            val wishlistItems by homeViewModel.wishlistItems.collectAsState()
            val brandProducts = allProducts.filter { it.brand.equals(brandName, ignoreCase = true) }
            com.example.fashionclick.ui.screens.product.ProductListingScreen(
                categoryTitle = brandName,
                products = brandProducts,
                subCategories = emptyList(),
                wishlistItems = wishlistItems,
                onToggleWishlist = { homeViewModel.toggleWishlist(it) },
                onProductClick = { productId -> navController.navigate("product/$productId") },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "product/{productId}",
            arguments = listOf(navArgument("productId") { type = NavType.StringType })
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId") ?: return@composable
            val allProducts by homeViewModel.allProducts.collectAsState()
            val product = allProducts.find { it.id == productId }
            if (product != null) {
                val wishlistItems by homeViewModel.wishlistItems.collectAsState()
                ProductDetailScreen(
                    product = product,
                    allProducts = allProducts,
                    onBack = { navController.popBackStack() },
                    onProductClick = { pId -> navController.navigate("product/$pId") },
                    onAddToCart = { p, qty, size, color ->
                        homeViewModel.addToCart(p, qty, size, color)
                    },
                    isWishlisted = wishlistItems.any { it.id == product.id },
                    onToggleWishlist = { homeViewModel.toggleWishlist(it) }
                )
            }
        }
    }
}

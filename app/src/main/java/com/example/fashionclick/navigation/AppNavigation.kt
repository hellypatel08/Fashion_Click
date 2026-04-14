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
import com.example.fashionclick.ui.screens.product.ProductDetailScreen
import com.example.fashionclick.viewmodel.AuthState
import com.example.fashionclick.viewmodel.AuthViewModel
import com.example.fashionclick.viewmodel.HomeViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val homeViewModel: HomeViewModel = viewModel()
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
                    navController.navigate("dashboard") {
                        popUpTo("signup") { inclusive = true }
                    }
                }
            )
        }
        composable("dashboard") {
            DashboardScreen(
                homeViewModel = homeViewModel,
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
                }
            )
        }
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
            
            // Get all products that belong to this category (via their subCategoryId mapping)
            val subCategoryIds = subCategories.map { it.id }
            val categoryProducts = allProducts.filter { it.subCategoryId in subCategoryIds || it.categoryLabel == parentCategory?.title }

            if (parentCategory != null) {
                com.example.fashionclick.ui.screens.product.ProductListingScreen(
                    categoryTitle = parentCategory.title,
                    products = categoryProducts,
                    subCategories = subCategories,
                    wishlistItems = wishlistItems,
                    onToggleWishlist = { homeViewModel.toggleWishlist(it) },
                    onProductClick = { productId ->
                        navController.navigate("product/$productId")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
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
                    onBack = { navController.popBackStack() },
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

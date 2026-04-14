package com.example.myfirstapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myfirstapp.model.CartItem
import com.example.myfirstapp.model.Listing
import com.example.myfirstapp.model.Order
import com.example.myfirstapp.model.ShippingInfo
import com.example.myfirstapp.model.User
import com.example.myfirstapp.model.UserRole
import com.example.myfirstapp.service.AuthService
import com.example.myfirstapp.service.CartStorage
import com.example.myfirstapp.service.MarketplaceStorage
import com.example.myfirstapp.ui.AddListingScreen
import com.example.myfirstapp.ui.AdminDashboardScreen
import com.example.myfirstapp.ui.CartScreen
import com.example.myfirstapp.ui.CheckoutScreen
import com.example.myfirstapp.ui.EditListingScreen
import com.example.myfirstapp.ui.EditProfileScreen
import com.example.myfirstapp.ui.HomeScreen
import com.example.myfirstapp.ui.ManageUsersScreen
import com.example.myfirstapp.ui.ModerateListingsScreen
import com.example.myfirstapp.ui.MyListingsScreen
import com.example.myfirstapp.ui.MyOrdersScreen
import com.example.myfirstapp.ui.OrderConfirmationScreen
import com.example.myfirstapp.ui.ProductDetailsScreen
import com.example.myfirstapp.ui.ProfileScreen
import com.example.myfirstapp.ui.SearchScreen
import com.example.myfirstapp.ui.SettingsScreen
import com.example.myfirstapp.ui.auth.AdminLoginScreen
import com.example.myfirstapp.ui.auth.AuthViewModel
import com.example.myfirstapp.ui.auth.LoginScreen
import com.example.myfirstapp.ui.auth.RegisterScreen

@Composable
fun AppNav(
    darkThemeEnabled: Boolean,
    onToggleTheme: () -> Unit
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current
    val cartStorage = remember { CartStorage(context) }
    val authService = remember { AuthService(context) }
    val marketplaceStorage = remember { MarketplaceStorage(context) }

    var isLoggedIn by remember { mutableStateOf(false) }
    var selectedListing by remember { mutableStateOf<Listing?>(null) }
    val cartItems = remember { mutableStateListOf<CartItem>() }
    var latestOrder by remember { mutableStateOf<Order?>(null) }
    val orderHistory = remember {
        mutableStateListOf<Order>().apply {
            addAll(marketplaceStorage.loadOrders())
        }
    }
    val sellerListings = remember {
        mutableStateListOf<Listing>().apply {
            addAll(marketplaceStorage.loadListings())
        }
    }

    var currentMode by remember { mutableStateOf(UserRole.BUYER) }
    var currentUser by remember {
        mutableStateOf(
            User(
                id = "demo-user",
                name = "GameTrade User",
                email = "user@gametrade.com",
                role = UserRole.BUYER,
                avatarUrl = null
            )
        )
    }

    var userRefreshKey by remember { mutableStateOf(0) }

    val allUsers = remember(currentUser, isLoggedIn, userRefreshKey) {
        authService.getAllUsers()
    }

    fun enrichListing(listing: Listing): Listing {
        if (listing.sellerName != "Seller" && !listing.sellerEmail.isNullOrBlank()) {
            return listing
        }

        val seller = allUsers.find { it.id == listing.sellerId }
        return if (seller != null) {
            listing.copy(
                sellerName = seller.name,
                sellerEmail = seller.email
            )
        } else {
            listing
        }
    }

    fun logout() {
        if (currentUser.email.isNotBlank()) {
            cartStorage.saveCart(currentUser.email, cartItems)
        }

        authViewModel.logout()
        isLoggedIn = false
        latestOrder = null
        selectedListing = null

        navController.navigate("login") {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {
        composable("login") {
            LoginScreen(
                viewModel = authViewModel,
                onGoToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate("register")
                },
                onGoToAdminLogin = {
                    authViewModel.clearMessages()
                    navController.navigate("adminLogin")
                },
                onLoginSuccess = { user ->
                    currentUser = user
                    currentMode = user.role
                    isLoggedIn = true

                    cartItems.clear()
                    cartItems.addAll(cartStorage.loadCart(user.email))

                    if (user.role == UserRole.ADMIN) {
                        navController.navigate("admin") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        navController.navigate("home/${user.role}") {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                }
            )
        }

        composable("adminLogin") {
            AdminLoginScreen(
                viewModel = authViewModel,
                onBack = { navController.popBackStack() },
                onAdminLoginSuccess = {
                    currentMode = UserRole.ADMIN
                    isLoggedIn = true
                    navController.navigate("admin") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("register") {
            RegisterScreen(
                viewModel = authViewModel,
                onGoToLogin = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable("home/{role}") { backStackEntry ->
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            val roleArg = backStackEntry.arguments?.getString("role")
            currentMode = when (roleArg) {
                "SELLER" -> UserRole.SELLER
                else -> UserRole.BUYER
            }

            HomeScreen(
                startingRole = currentMode,
                featuredListings = sellerListings
                    .filter { it.status.equals("Active", ignoreCase = true) }
                    .map(::enrichListing)
                    .sortedByDescending { it.createdAt },
                onOpenSearch = { navController.navigate("search") },
                onOpenCart = { navController.navigate("cart") },
                onOpenMyListings = { navController.navigate("myListings") },
                onOpenAddListing = { navController.navigate("addListing") },
                onOpenListing = { listing ->
                    selectedListing = listing
                    navController.navigate("details")
                },
                onOpenProfile = { navController.navigate("profile") },
                onLogout = { logout() }
            )
        }

        composable("search") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            SearchScreen(
                listings = sellerListings.map(::enrichListing),
                onOpenListing = { listing ->
                    selectedListing = listing
                    navController.navigate("details")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("details") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            selectedListing?.let { listing ->
                ProductDetailsScreen(
                    listing = listing,
                    onAddToCart = {
                        val existingItem = cartItems.find { it.listing.id == listing.id }
                        if (existingItem != null) {
                            val index = cartItems.indexOf(existingItem)
                            cartItems[index] = existingItem.copy(quantity = existingItem.quantity + 1)
                        } else {
                            cartItems.add(CartItem(listing = listing, quantity = 1))
                        }

                        cartStorage.saveCart(currentUser.email, cartItems)
                        navController.navigate("cart")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable("cart") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            CartScreen(
                cartItems = cartItems,
                onBack = { navController.popBackStack() },
                onCheckout = { navController.navigate("checkout") }
            )
        }

        composable("checkout") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            CheckoutScreen(
                cartItems = cartItems,
                onPlaceOrder = { shippingInfo: ShippingInfo, paymentMethod: String ->
                    val total = cartItems.sumOf { it.listing.price * it.quantity }

                    latestOrder = Order(
                        id = "ORD-${System.currentTimeMillis()}",
                        buyerId = currentUser.id,
                        buyerName = currentUser.name,
                        buyerEmail = currentUser.email,
                        items = cartItems.toList(),
                        total = total,
                        paymentMethod = paymentMethod,
                        shippingInfo = shippingInfo,
                        status = "Confirmed",
                        createdAt = "2026-04-13"
                    )

                    latestOrder?.let {
                        orderHistory.add(0, it)
                        marketplaceStorage.saveOrders(orderHistory)
                    }

                    cartItems.clear()
                    cartStorage.clearCart(currentUser.email)
                    navController.navigate("confirmation")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("confirmation") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            latestOrder?.let { order ->
                OrderConfirmationScreen(
                    orderId = order.id,
                    onBackToHome = {
                        navController.navigate("home/BUYER") {
                            popUpTo("home/BUYER") { inclusive = true }
                        }
                    }
                )
            }
        }

        composable("myOrders") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            MyOrdersScreen(
                orders = orderHistory.filter { it.buyerEmail.equals(currentUser.email, ignoreCase = true) },
                onBack = { navController.popBackStack() }
            )
        }

        composable("myListings") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            MyListingsScreen(
                listings = sellerListings
                    .filter { it.sellerId == currentUser.id || currentMode == UserRole.ADMIN }
                    .map(::enrichListing),
                onAddListing = { navController.navigate("addListing") },
                onEditListing = { listing ->
                    selectedListing = listing
                    navController.navigate("editListing")
                },
                onDeleteListing = { listing ->
                    sellerListings.removeAll { it.id == listing.id }
                    marketplaceStorage.saveListings(sellerListings)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("addListing") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            AddListingScreen(
                onSave = { listing ->
                    sellerListings.add(
                        listing.copy(
                            sellerId = currentUser.id,
                            sellerName = currentUser.name,
                            sellerEmail = currentUser.email
                        )
                    )
                    marketplaceStorage.saveListings(sellerListings)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("editListing") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            selectedListing?.let { listing ->
                EditListingScreen(
                    listing = listing,
                    onSave = { updatedListing ->
                        val index = sellerListings.indexOfFirst { it.id == updatedListing.id }
                        if (index != -1) {
                            sellerListings[index] = updatedListing
                            marketplaceStorage.saveListings(sellerListings)
                        }
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable("profile") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            ProfileScreen(
                user = currentUser,
                currentMode = currentMode,
                onAvatarSelected = { newAvatar ->
                    val updated = currentUser.copy(avatarUrl = newAvatar)
                    currentUser = updated
                    authViewModel.updateProfile(updated)
                },
                onEditProfile = { navController.navigate("editProfile") },
                onViewOrders = { navController.navigate("myOrders") },
                onViewMyListings = { navController.navigate("myListings") },
                onOpenSettings = { navController.navigate("settings") },
                onSwitchMode = {
                    currentMode = if (currentMode == UserRole.BUYER) UserRole.SELLER else UserRole.BUYER
                    navController.navigate("home/$currentMode")
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("editProfile") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            EditProfileScreen(
                user = currentUser,
                onSave = { updatedUser ->
                    currentUser = updatedUser
                    authViewModel.updateProfile(updatedUser)
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("settings") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            SettingsScreen(
                darkThemeEnabled = darkThemeEnabled,
                onToggleTheme = onToggleTheme,
                onLogout = { logout() },
                onBack = { navController.popBackStack() }
            )
        }

        composable("admin") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            AdminDashboardScreen(
                users = allUsers,
                listings = sellerListings.map(::enrichListing),
                orders = orderHistory,
                onUpdateOrderStatus = { order, newStatus ->
                    val index = orderHistory.indexOfFirst { it.id == order.id }
                    if (index != -1) {
                        orderHistory[index] = orderHistory[index].copy(status = newStatus)
                        marketplaceStorage.saveOrders(orderHistory)
                    }
                },
                onDeleteOrder = { order ->
                    orderHistory.removeAll { it.id == order.id }
                    marketplaceStorage.saveOrders(orderHistory)
                },
                onManageUsers = { navController.navigate("manageUsers") },
                onModerateListings = { navController.navigate("moderateListings") },
                onBack = { navController.popBackStack() },
                onLogout = { logout() }
            )
        }

        composable("manageUsers") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            ManageUsersScreen(
                users = allUsers,
                onDeleteUser = { user ->
                    val deleted = authService.deleteUser(user.id)
                    if (deleted) {
                        userRefreshKey++
                        orderHistory.removeAll { it.buyerId == user.id }
                        sellerListings.removeAll { it.sellerId == user.id }
                        marketplaceStorage.saveOrders(orderHistory)
                        marketplaceStorage.saveListings(sellerListings)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable("moderateListings") {
            if (!isLoggedIn) {
                AuthGuard(navController)
                return@composable
            }

            ModerateListingsScreen(
                listings = sellerListings.map(::enrichListing),
                onToggleListingStatus = { listing ->
                    val index = sellerListings.indexOfFirst { it.id == listing.id }
                    if (index != -1) {
                        val updated = sellerListings[index].copy(
                            status = if (sellerListings[index].status.equals("Active", ignoreCase = true)) {
                                "Disabled"
                            } else {
                                "Active"
                            }
                        )
                        sellerListings[index] = updated
                        marketplaceStorage.saveListings(sellerListings)
                    }
                },
                onRemoveListing = { listing ->
                    sellerListings.removeAll { it.id == listing.id }
                    marketplaceStorage.saveListings(sellerListings)
                },
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
private fun AuthGuard(navController: NavHostController) {
    LaunchedEffect(Unit) {
        navController.navigate("login") {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.BekwaiRepository
import com.example.data.MenuItem
import com.example.data.local.BekwaiDatabase
import com.example.ui.BekwaiViewModel
import com.example.ui.BekwaiViewModelFactory
import com.example.ui.screens.AccountSheet
import com.example.ui.screens.AdminPortalScreen
import com.example.ui.screens.CartCheckoutSheet
import com.example.ui.screens.ItemDetailSheet
import com.example.ui.screens.OrderTrackingScreen
import com.example.ui.screens.StorefrontScreen
import com.example.ui.theme.BekwaiBestFoodTheme
import com.example.ui.theme.InkDark

private const val ROUTE_STOREFRONT = "storefront"
private const val ROUTE_TRACK = "track"
private const val ROUTE_ADMIN = "admin"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )

        val database = BekwaiDatabase.getInstance(applicationContext)
        val repository = BekwaiRepository(database)

        setContent {
            BekwaiBestFoodTheme {
                val viewModel: BekwaiViewModel = viewModel(
                    factory = BekwaiViewModelFactory(repository),
                )
                BekwaiAppRoot(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun BekwaiAppRoot(viewModel: BekwaiViewModel) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val allMenuItems by viewModel.allMenuItems.collectAsStateWithLifecycle()
    val popularItems by viewModel.popularMenuItems.collectAsStateWithLifecycle()
    val filteredItems by viewModel.filteredMenuItems.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val cartCount by viewModel.cartItemCount.collectAsStateWithLifecycle()
    val cartSubtotal by viewModel.cartSubtotalPesewas.collectAsStateWithLifecycle()
    val checkoutForm by viewModel.checkoutForm.collectAsStateWithLifecycle()
    val currentCustomer by viewModel.currentCustomer.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val customerAuthError by viewModel.customerAuthError.collectAsStateWithLifecycle()
    val currentAdmin by viewModel.currentAdmin.collectAsStateWithLifecycle()
    val adminAuthError by viewModel.adminAuthError.collectAsStateWithLifecycle()
    val adminTab by viewModel.adminTab.collectAsStateWithLifecycle()
    val adminOrderFilter by viewModel.adminOrderFilter.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val filteredAdminOrders by viewModel.filteredAdminOrders.collectAsStateWithLifecycle()
    val trackedOrderCode by viewModel.trackedOrderCode.collectAsStateWithLifecycle()
    val trackedOrder by viewModel.trackedOrder.collectAsStateWithLifecycle()
    val recentGuestCodes by viewModel.recentGuestCodes.collectAsStateWithLifecycle()

    var activeDishForCustomization by remember { mutableStateOf<MenuItem?>(null) }
    var showCartSheet by remember { mutableStateOf(false) }
    var showAccountSheet by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short,
            )
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = ROUTE_STOREFRONT,
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() },
        ) {
            composable(ROUTE_STOREFRONT) {
                StorefrontScreen(
                    popularItems = popularItems,
                    filteredItems = filteredItems,
                    selectedCategory = selectedCategory,
                    searchQuery = searchQuery,
                    cartCount = cartCount,
                    cartSubtotalPesewas = cartSubtotal,
                    currentCustomer = currentCustomer,
                    onSelectCategory = viewModel::selectCategory,
                    onSearchChange = viewModel::updateSearchQuery,
                    onDishClick = { dish -> activeDishForCustomization = dish },
                    onQuickAdd = viewModel::addQuickItem,
                    onOpenCart = { showCartSheet = true },
                    onOpenTrackOrder = {
                        navController.navigate(ROUTE_TRACK) {
                            launchSingleTop = true
                        }
                    },
                    onOpenAccount = {
                        viewModel.clearCustomerAuthError()
                        showAccountSheet = true
                    },
                    onOpenAdmin = {
                        viewModel.clearAdminAuthError()
                        navController.navigate(ROUTE_ADMIN) {
                            launchSingleTop = true
                        }
                    },
                )
            }

            composable(ROUTE_TRACK) {
                OrderTrackingScreen(
                    trackedCode = trackedOrderCode,
                    order = trackedOrder,
                    recentCodes = (customerOrders.map { it.code } + recentGuestCodes).distinct().take(5),
                    onBackClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate(ROUTE_STOREFRONT)
                        }
                    },
                    onLookupCode = viewModel::selectTrackedOrderCode,
                    onRefresh = { viewModel.selectTrackedOrderCode(trackedOrderCode) },
                )
            }

            composable(ROUTE_ADMIN) {
                AdminPortalScreen(
                    currentAdmin = currentAdmin,
                    authError = adminAuthError,
                    activeTab = adminTab,
                    orderFilter = adminOrderFilter,
                    allOrders = allOrders,
                    filteredOrders = filteredAdminOrders,
                    menuItems = allMenuItems,
                    onBackToStorefront = {
                        if (!navController.popBackStack()) {
                            navController.navigate(ROUTE_STOREFRONT)
                        }
                    },
                    onSignIn = viewModel::signInAdmin,
                    onClearError = viewModel::clearAdminAuthError,
                    onSignOut = viewModel::signOutAdmin,
                    onSelectTab = viewModel::selectAdminTab,
                    onSelectFilter = viewModel::selectAdminFilter,
                    onConfirmPayment = viewModel::confirmPayment,
                    onAdvanceStatus = viewModel::advanceOrderStatus,
                    onCancelOrder = viewModel::cancelOrder,
                    onToggleDishStock = viewModel::toggleDishStock,
                )
            }
        }

        // Modal Bottom Sheets
        activeDishForCustomization?.let { dish ->
            ItemDetailSheet(
                dish = dish,
                onDismiss = { activeDishForCustomization = null },
                onAddToCart = { portion, spice, addOns, note, qty ->
                    viewModel.addToCart(
                        menuItem = dish,
                        portionSize = portion,
                        spiceLevel = spice,
                        selectedAddOns = addOns,
                        specialInstructions = note,
                        quantity = qty,
                    )
                    activeDishForCustomization = null
                },
            )
        }

        if (showCartSheet) {
            CartCheckoutSheet(
                cartItems = cartItems,
                form = checkoutForm,
                onDismiss = { showCartSheet = false },
                onUpdateQuantity = viewModel::updateCartItemQuantity,
                onUpdateForm = viewModel::updateCheckoutForm,
                onSubmitOrder = { simulateMomoPaid ->
                    viewModel.placeOrder(simulateMomoPaid = simulateMomoPaid) { placedOrder ->
                        showCartSheet = false
                        viewModel.selectTrackedOrderCode(placedOrder.code)
                        navController.navigate(ROUTE_TRACK) {
                            launchSingleTop = true
                        }
                    }
                },
            )
        }

        if (showAccountSheet) {
            AccountSheet(
                currentCustomer = currentCustomer,
                pastOrders = customerOrders,
                authError = customerAuthError,
                onDismiss = { showAccountSheet = false },
                onSignIn = { phone, password ->
                    viewModel.signInCustomer(phone, password) { }
                },
                onCreateAccount = { name, phone, landmark, password ->
                    viewModel.createCustomerAccount(name, phone, landmark, password) { }
                },
                onClearError = viewModel::clearCustomerAuthError,
                onSignOut = viewModel::signOutCustomer,
                onTrackOrder = { code ->
                    showAccountSheet = false
                    viewModel.selectTrackedOrderCode(code)
                    navController.navigate(ROUTE_TRACK) {
                        launchSingleTop = true
                    }
                },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (cartCount > 0) 80.dp else 16.dp, start = 16.dp, end = 16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = InkDark,
                contentColor = Color.White,
            )
        }
    }
}

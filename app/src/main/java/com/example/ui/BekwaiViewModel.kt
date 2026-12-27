package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AddOnOption
import com.example.data.AuthResult
import com.example.data.BekwaiRepository
import com.example.data.CartItem
import com.example.data.DELIVERY_ZONES
import com.example.data.DeliveryZone
import com.example.data.FulfillmentType
import com.example.data.MenuCategory
import com.example.data.MenuItem
import com.example.data.MoMoNetwork
import com.example.data.OrderRecord
import com.example.data.OrderStatus
import com.example.data.PaymentMethod
import com.example.data.PortionSize
import com.example.data.SpiceLevel
import com.example.data.UserProfile
import com.example.data.normalizeGhanaPhone
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class AdminOrderFilter(val label: String) {
    ALL("All"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
}

enum class AdminTab(val label: String) {
    ORDERS_QUEUE("Orders Queue"),
    MENU_STOCK("Menu Stock"),
}

data class CheckoutFormState(
    val fulfillmentType: FulfillmentType = FulfillmentType.DELIVERY,
    val customerName: String = "",
    val customerPhone: String = "",
    val selectedZone: DeliveryZone = DELIVERY_ZONES.first(),
    val landmark: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.MOMO,
    val momoNetwork: MoMoNetwork = MoMoNetwork.MTN,
    val momoNumber: String = "",
    val errorMessage: String? = null,
    val isSubmitting: Boolean = false,
)

class BekwaiViewModel(private val repository: BekwaiRepository) : ViewModel() {

    private val _selectedCategory = MutableStateFlow(MenuCategory.ALL)
    val selectedCategory: StateFlow<MenuCategory> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _checkoutForm = MutableStateFlow(CheckoutFormState())
    val checkoutForm: StateFlow<CheckoutFormState> = _checkoutForm.asStateFlow()

    private val _currentCustomer = MutableStateFlow<UserProfile?>(null)
    val currentCustomer: StateFlow<UserProfile?> = _currentCustomer.asStateFlow()

    private val _customerAuthError = MutableStateFlow<String?>(null)
    val customerAuthError: StateFlow<String?> = _customerAuthError.asStateFlow()

    private val _currentAdmin = MutableStateFlow<UserProfile?>(null)
    val currentAdmin: StateFlow<UserProfile?> = _currentAdmin.asStateFlow()

    private val _adminAuthError = MutableStateFlow<String?>(null)
    val adminAuthError: StateFlow<String?> = _adminAuthError.asStateFlow()

    private val _adminTab = MutableStateFlow(AdminTab.ORDERS_QUEUE)
    val adminTab: StateFlow<AdminTab> = _adminTab.asStateFlow()

    private val _adminOrderFilter = MutableStateFlow(AdminOrderFilter.ALL)
    val adminOrderFilter: StateFlow<AdminOrderFilter> = _adminOrderFilter.asStateFlow()

    private val _trackedOrderCode = MutableStateFlow("BBF-1042")
    val trackedOrderCode: StateFlow<String> = _trackedOrderCode.asStateFlow()

    private val _recentGuestCodes = MutableStateFlow<List<String>>(listOf("BBF-1042"))
    val recentGuestCodes: StateFlow<List<String>> = _recentGuestCodes.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _isMenuReady = MutableStateFlow(false)
    val isMenuReady: StateFlow<Boolean> = _isMenuReady.asStateFlow()

    val allMenuItems: StateFlow<List<MenuItem>> = repository.menuItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredMenuItems: StateFlow<List<MenuItem>> = combine(
        allMenuItems,
        _selectedCategory,
        _searchQuery,
    ) { items, category, query ->
        val trimmed = query.trim().lowercase()
        items.filter { dish ->
            val matchesCategory = category == MenuCategory.ALL || dish.category == category
            val matchesQuery = trimmed.isEmpty() ||
                dish.name.lowercase().contains(trimmed) ||
                dish.shortDescription.lowercase().contains(trimmed) ||
                dish.category.label.lowercase().contains(trimmed)
            matchesCategory && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val popularMenuItems: StateFlow<List<MenuItem>> = allMenuItems
        .combine(_selectedCategory) { items, _ -> items.filter { it.isPopular } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderRecord>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredAdminOrders: StateFlow<List<OrderRecord>> = combine(
        allOrders,
        _adminOrderFilter,
    ) { orders, filter ->
        when (filter) {
            AdminOrderFilter.ALL -> orders
            AdminOrderFilter.ACTIVE -> orders.filter { it.isActive }
            AdminOrderFilter.COMPLETED -> orders.filter { it.status == OrderStatus.COMPLETED }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val trackedOrder: StateFlow<OrderRecord?> = _trackedOrderCode
        .flatMapLatest { code ->
            if (code.isBlank()) flowOf(null)
            else repository.observeOrder(code)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val customerOrders: StateFlow<List<OrderRecord>> = _currentCustomer
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else repository.observeOrdersForPhone(user.phone)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartItemCount: StateFlow<Int> = _cartItems
        .combine(_selectedCategory) { items, _ -> items.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cartSubtotalPesewas: StateFlow<Int> = _cartItems
        .combine(_selectedCategory) { items, _ -> items.sumOf { it.lineTotalPesewas } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isMenuReady.value = true
        }
    }

    fun selectCategory(category: MenuCategory) {
        _selectedCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addQuickItem(menuItem: MenuItem) {
        if (!menuItem.isInStock) {
            emitToast("${menuItem.name} is currently sold out.")
            return
        }
        addToCart(
            menuItem = menuItem,
            portionSize = PortionSize.REGULAR,
            spiceLevel = if (menuItem.allowsSpice) SpiceLevel.MEDIUM else null,
            selectedAddOns = emptyList(),
            specialInstructions = "",
            quantity = 1,
        )
    }

    fun addToCart(
        menuItem: MenuItem,
        portionSize: PortionSize,
        spiceLevel: SpiceLevel?,
        selectedAddOns: List<AddOnOption>,
        specialInstructions: String,
        quantity: Int,
    ) {
        if (!menuItem.isInStock) {
            emitToast("${menuItem.name} is currently sold out.")
            return
        }
        val cleanNote = specialInstructions.trim()
        val addOnIds = selectedAddOns.map { it.id }.sorted()
        _cartItems.update { current ->
            val existingIndex = current.indexOfFirst {
                it.menuItem.id == menuItem.id &&
                    it.portionSize == portionSize &&
                    it.spiceLevel == spiceLevel &&
                    it.selectedAddOns.map { a -> a.id }.sorted() == addOnIds &&
                    it.specialInstructions == cleanNote
            }
            if (existingIndex >= 0) {
                current.toMutableList().apply {
                    val existing = this[existingIndex]
                    this[existingIndex] = existing.copy(quantity = existing.quantity + quantity)
                }
            } else {
                current + CartItem(
                    cartItemId = UUID.randomUUID().toString(),
                    menuItem = menuItem,
                    portionSize = portionSize,
                    spiceLevel = spiceLevel,
                    selectedAddOns = selectedAddOns,
                    specialInstructions = cleanNote,
                    quantity = quantity,
                )
            }
        }
        emitToast("Added ${menuItem.name} to cart")
    }

    fun updateCartItemQuantity(cartItemId: String, delta: Int) {
        _cartItems.update { current ->
            current.mapNotNull { item ->
                if (item.cartItemId == cartItemId) {
                    val nextQty = item.quantity + delta
                    if (nextQty <= 0) null else item.copy(quantity = nextQty)
                } else {
                    item
                }
            }
        }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }

    fun updateCheckoutForm(transform: (CheckoutFormState) -> CheckoutFormState) {
        _checkoutForm.update { transform(it).copy(errorMessage = null) }
    }

    fun placeOrder(
        simulateMomoPaid: Boolean,
        onOrderPlaced: (OrderRecord) -> Unit,
    ) {
        val items = _cartItems.value
        val form = _checkoutForm.value
        if (items.isEmpty()) {
            _checkoutForm.update { it.copy(errorMessage = "Your cart is empty.") }
            return
        }
        if (form.customerName.trim().length < 2) {
            _checkoutForm.update { it.copy(errorMessage = "Please enter your name.") }
            return
        }
        val cleanPhone = normalizeGhanaPhone(form.customerPhone)
        if (cleanPhone.length < 9) {
            _checkoutForm.update { it.copy(errorMessage = "Enter a valid phone number (e.g. 059 456 4439).") }
            return
        }
        if (form.fulfillmentType == FulfillmentType.DELIVERY && form.landmark.trim().isEmpty()) {
            _checkoutForm.update { it.copy(errorMessage = "Add a nearby landmark so our rider finds you fast.") }
            return
        }
        if (form.paymentMethod == PaymentMethod.MOMO && normalizeGhanaPhone(form.momoNumber).length < 9) {
            _checkoutForm.update { it.copy(errorMessage = "Enter your MoMo wallet number.") }
            return
        }

        _checkoutForm.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val order = repository.placeOrder(
                customerName = form.customerName,
                customerPhone = form.customerPhone,
                signedInPhone = _currentCustomer.value?.phone,
                fulfillmentType = form.fulfillmentType,
                selectedZone = if (form.fulfillmentType == FulfillmentType.DELIVERY) form.selectedZone else null,
                landmark = form.landmark,
                paymentMethod = form.paymentMethod,
                momoNetwork = if (form.paymentMethod == PaymentMethod.MOMO) form.momoNetwork else null,
                momoNumber = if (form.paymentMethod == PaymentMethod.MOMO) form.momoNumber else null,
                simulateMomoPaid = simulateMomoPaid,
                cartItems = items,
            )
            _cartItems.value = emptyList()
            _trackedOrderCode.value = order.code
            _recentGuestCodes.update { listOf(order.code) + it.filterNot { c -> c == order.code }.take(4) }
            _checkoutForm.update { it.copy(isSubmitting = false, errorMessage = null) }
            emitToast("Order #${order.code} sent to the kitchen!")
            onOrderPlaced(order)
        }
    }

    fun selectTrackedOrderCode(code: String) {
        val cleaned = code.trim().uppercase().removePrefix("#")
        if (cleaned.isNotEmpty()) {
            _trackedOrderCode.value = cleaned
        }
    }

    fun signInCustomer(phone: String, password: String, onSuccess: () -> Unit) {
        _customerAuthError.value = null
        viewModelScope.launch {
            when (val result = repository.signIn(phone, password, requireAdmin = false)) {
                is AuthResult.Success -> {
                    _currentCustomer.value = result.profile
                    _checkoutForm.update { form ->
                        form.copy(
                            customerName = form.customerName.ifBlank { result.profile.name },
                            customerPhone = form.customerPhone.ifBlank { result.profile.phone },
                            momoNumber = form.momoNumber.ifBlank { result.profile.phone },
                            landmark = form.landmark.ifBlank { result.profile.defaultLandmark },
                        )
                    }
                    emitToast("Welcome back, ${result.profile.name}!")
                    onSuccess()
                }
                is AuthResult.Error -> _customerAuthError.value = result.message
            }
        }
    }

    fun createCustomerAccount(
        name: String,
        phone: String,
        landmark: String,
        password: String,
        onSuccess: () -> Unit,
    ) {
        _customerAuthError.value = null
        viewModelScope.launch {
            when (val result = repository.createCustomerAccount(name, phone, landmark, password)) {
                is AuthResult.Success -> {
                    _currentCustomer.value = result.profile
                    _checkoutForm.update { form ->
                        form.copy(
                            customerName = result.profile.name,
                            customerPhone = result.profile.phone,
                            momoNumber = result.profile.phone,
                            landmark = result.profile.defaultLandmark,
                        )
                    }
                    emitToast("Account created! Happy ordering.")
                    onSuccess()
                }
                is AuthResult.Error -> _customerAuthError.value = result.message
            }
        }
    }

    fun clearCustomerAuthError() {
        _customerAuthError.value = null
    }

    fun signOutCustomer() {
        _currentCustomer.value = null
        emitToast("Signed out of customer account.")
    }

    fun signInAdmin(phone: String, password: String) {
        _adminAuthError.value = null
        viewModelScope.launch {
            when (val result = repository.signIn(phone, password, requireAdmin = true)) {
                is AuthResult.Success -> {
                    _currentAdmin.value = result.profile
                    emitToast("Signed in to Kitchen Portal")
                }
                is AuthResult.Error -> _adminAuthError.value = result.message
            }
        }
    }

    fun clearAdminAuthError() {
        _adminAuthError.value = null
    }

    fun signOutAdmin() {
        _currentAdmin.value = null
        _adminTab.value = AdminTab.ORDERS_QUEUE
    }

    fun selectAdminTab(tab: AdminTab) {
        _adminTab.value = tab
    }

    fun selectAdminFilter(filter: AdminOrderFilter) {
        _adminOrderFilter.value = filter
    }

    fun advanceOrderStatus(order: OrderRecord) {
        val next = order.nextStatus() ?: return
        viewModelScope.launch {
            repository.advanceOrderStatus(order.code, next)
            emitToast("#${order.code} → ${next.label}")
        }
    }

    fun cancelOrder(order: OrderRecord) {
        viewModelScope.launch {
            repository.advanceOrderStatus(order.code, OrderStatus.CANCELLED)
            emitToast("#${order.code} cancelled")
        }
    }

    fun confirmPayment(order: OrderRecord) {
        viewModelScope.launch {
            repository.confirmOrderPayment(order.code)
            emitToast("Payment confirmed for #${order.code}")
        }
    }

    fun toggleDishStock(dish: MenuItem, inStock: Boolean) {
        viewModelScope.launch {
            repository.setDishStock(dish.id, inStock)
            emitToast("${dish.name} marked ${if (inStock) "In Stock" else "Sold Out"}")
        }
    }

    private fun emitToast(message: String) {
        _toastMessage.tryEmit(message)
    }
}

class BekwaiViewModelFactory(private val repository: BekwaiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BekwaiViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BekwaiViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

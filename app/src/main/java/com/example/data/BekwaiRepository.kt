package com.example.data

import com.example.data.local.BekwaiDatabase
import com.example.data.local.MenuItemEntity
import com.example.data.local.OrderEntity
import com.example.data.local.OrderItemEntity
import com.example.data.local.OrderWithItems
import com.example.data.local.UserAccountEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

sealed interface AuthResult {
    data class Success(val profile: UserProfile) : AuthResult
    data class Error(val message: String) : AuthResult
}

class BekwaiRepository(private val database: BekwaiDatabase) {
    private val menuDao = database.menuItemDao()
    private val orderDao = database.orderDao()
    private val userDao = database.userAccountDao()

    val menuItems: Flow<List<MenuItem>> = menuDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val allOrders: Flow<List<OrderRecord>> = orderDao.observeAllOrders().map { list ->
        list.map { it.toDomain() }
    }

    fun observeOrder(code: String): Flow<OrderRecord?> =
        orderDao.observeOrderByCode(code.trim().uppercase()).map { it?.toDomain() }

    fun observeOrdersForPhone(phone: String): Flow<List<OrderRecord>> =
        orderDao.observeOrdersForPhone(normalizeGhanaPhone(phone)).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (menuDao.count() == 0) {
            menuDao.insertAll(SeedData.initialMenuItems)
        }
        if (orderDao.count() == 0) {
            SeedData.createStarterOrders().forEach { (order, items) ->
                orderDao.insertOrderWithItems(order, items)
            }
        }
        if (userDao.findByPhone("0590000000") == null) {
            userDao.insert(SeedData.createDefaultAdminAccount())
        }
    }

    suspend fun setDishStock(dishId: String, inStock: Boolean) = withContext(Dispatchers.IO) {
        menuDao.updateStock(dishId, inStock)
    }

    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        signedInPhone: String?,
        fulfillmentType: FulfillmentType,
        selectedZone: DeliveryZone?,
        landmark: String,
        paymentMethod: PaymentMethod,
        momoNetwork: MoMoNetwork?,
        momoNumber: String?,
        simulateMomoPaid: Boolean,
        cartItems: List<CartItem>,
    ): OrderRecord = withContext(Dispatchers.IO) {
        val code = AuthCrypto.generateOrderCode()
        val subtotal = cartItems.sumOf { it.lineTotalPesewas }
        val deliveryFee = if (fulfillmentType == FulfillmentType.DELIVERY) {
            selectedZone?.feePesewas ?: 1000
        } else 0
        val total = subtotal + deliveryFee
        val paymentRef = when (paymentMethod) {
            PaymentMethod.MOMO -> AuthCrypto.generatePaymentRef("MOMO")
            PaymentMethod.BANK_TRANSFER -> code
            PaymentMethod.CASH_ON_DELIVERY -> AuthCrypto.generatePaymentRef("CASH")
        }
        val paymentStatus = if (paymentMethod == PaymentMethod.MOMO && simulateMomoPaid) {
            PaymentStatus.PAID
        } else {
            PaymentStatus.PENDING
        }
        val etaLabel = if (fulfillmentType == FulfillmentType.PICKUP) {
            "15–20 mins"
        } else {
            selectedZone?.etaLabel?.replace("~", "")?.let { "$it – 35 mins" } ?: "20–35 mins"
        }
        val normalizedPhone = normalizeGhanaPhone(customerPhone)
        val orderEntity = OrderEntity(
            code = code,
            customerName = customerName.trim(),
            customerPhone = normalizedPhone,
            userPhone = signedInPhone?.let(::normalizeGhanaPhone),
            fulfillmentType = fulfillmentType.name,
            zoneName = if (fulfillmentType == FulfillmentType.DELIVERY) selectedZone?.name else null,
            landmark = if (fulfillmentType == FulfillmentType.DELIVERY) landmark.trim() else "Counter Pickup",
            etaLabel = etaLabel,
            paymentMethod = paymentMethod.name,
            momoNetwork = if (paymentMethod == PaymentMethod.MOMO) momoNetwork?.name else null,
            momoNumber = if (paymentMethod == PaymentMethod.MOMO) normalizeGhanaPhone(momoNumber.orEmpty()) else null,
            paymentStatus = paymentStatus.name,
            paymentRef = paymentRef,
            status = OrderStatus.RECEIVED.name,
            subtotalPesewas = subtotal,
            deliveryFeePesewas = deliveryFee,
            totalPesewas = total,
            createdAtMillis = System.currentTimeMillis(),
        )
        val itemEntities = cartItems.map { item ->
            OrderItemEntity(
                orderCode = code,
                name = item.menuItem.name,
                portionLabel = if (item.menuItem.allowsPortions) item.portionSize.label else null,
                spiceLabel = if (item.menuItem.allowsSpice) item.spiceLevel?.label else null,
                addOnsSummary = item.selectedAddOns.joinToString(", ") { it.name.substringBefore(" (") },
                specialInstructions = item.specialInstructions.trim(),
                quantity = item.quantity,
                unitPricePesewas = item.unitPricePesewas,
                lineTotalPesewas = item.lineTotalPesewas,
            )
        }
        orderDao.insertOrderWithItems(orderEntity, itemEntities)
        OrderWithItems(orderEntity, itemEntities).toDomain()
    }

    suspend fun advanceOrderStatus(code: String, newStatus: OrderStatus) = withContext(Dispatchers.IO) {
        orderDao.updateStatus(code, newStatus.name)
    }

    suspend fun confirmOrderPayment(code: String) = withContext(Dispatchers.IO) {
        orderDao.updatePaymentStatus(code, PaymentStatus.PAID.name)
    }

    suspend fun signIn(phone: String, password: String, requireAdmin: Boolean = false): AuthResult =
        withContext(Dispatchers.IO) {
            val normalized = normalizeGhanaPhone(phone)
            if (normalized.length < 9) {
                return@withContext AuthResult.Error("Enter a valid phone number.")
            }
            if (password.isBlank()) {
                return@withContext AuthResult.Error("Enter your password.")
            }
            val account = userDao.findByPhone(normalized)
                ?: return@withContext AuthResult.Error("Account not found for that phone number.")
            if (!AuthCrypto.verifyPassword(password, account.passwordSalt, account.passwordHash)) {
                return@withContext AuthResult.Error("Incorrect password. Please try again.")
            }
            val role = runCatching { UserRole.valueOf(account.role) }.getOrDefault(UserRole.CUSTOMER)
            if (requireAdmin && role != UserRole.ADMIN) {
                return@withContext AuthResult.Error("Authorized kitchen managers only.")
            }
            AuthResult.Success(
                UserProfile(
                    phone = account.phone,
                    name = account.name,
                    defaultLandmark = account.defaultLandmark,
                    role = role,
                ),
            )
        }

    suspend fun createCustomerAccount(
        name: String,
        phone: String,
        landmark: String,
        password: String,
    ): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeGhanaPhone(phone)
        if (name.trim().length < 2) {
            return@withContext AuthResult.Error("Please enter your full name.")
        }
        if (normalized.length < 9) {
            return@withContext AuthResult.Error("Enter a valid Ghana phone number.")
        }
        if (password.length < 6) {
            return@withContext AuthResult.Error("Password must be at least 6 characters.")
        }
        if (userDao.findByPhone(normalized) != null) {
            return@withContext AuthResult.Error("An account with this phone number already exists.")
        }
        val salt = AuthCrypto.generateSalt()
        val hash = AuthCrypto.hashPassword(password, salt)
        val entity = UserAccountEntity(
            phone = normalized,
            name = name.trim(),
            defaultLandmark = landmark.trim(),
            role = UserRole.CUSTOMER.name,
            passwordSalt = salt,
            passwordHash = hash,
            createdAtMillis = System.currentTimeMillis(),
        )
        userDao.insert(entity)
        AuthResult.Success(
            UserProfile(
                phone = entity.phone,
                name = entity.name,
                defaultLandmark = entity.defaultLandmark,
                role = UserRole.CUSTOMER,
            ),
        )
    }
}

private fun MenuItemEntity.toDomain(): MenuItem = MenuItem(
    id = id,
    name = name,
    shortDescription = shortDescription,
    category = runCatching { MenuCategory.valueOf(category) }.getOrDefault(MenuCategory.CHECK_CHECK),
    pricePesewas = pricePesewas,
    imageKey = imageKey,
    badge = badge?.let { runCatching { DishBadge.valueOf(it) }.getOrNull() },
    isPopular = isPopular,
    isInStock = isInStock,
    allowsSpice = allowsSpice,
    allowsPortions = allowsPortions,
    allowsAddOns = allowsAddOns,
)

private fun OrderWithItems.toDomain(): OrderRecord = OrderRecord(
    code = order.code,
    customerName = order.customerName,
    customerPhone = order.customerPhone,
    userPhone = order.userPhone,
    fulfillmentType = runCatching { FulfillmentType.valueOf(order.fulfillmentType) }
        .getOrDefault(FulfillmentType.DELIVERY),
    zoneName = order.zoneName,
    landmark = order.landmark,
    etaLabel = order.etaLabel,
    paymentMethod = runCatching { PaymentMethod.valueOf(order.paymentMethod) }
        .getOrDefault(PaymentMethod.MOMO),
    momoNetwork = order.momoNetwork?.let { runCatching { MoMoNetwork.valueOf(it) }.getOrNull() },
    momoNumber = order.momoNumber,
    paymentStatus = runCatching { PaymentStatus.valueOf(order.paymentStatus) }
        .getOrDefault(PaymentStatus.PENDING),
    paymentRef = order.paymentRef,
    status = runCatching { OrderStatus.valueOf(order.status) }.getOrDefault(OrderStatus.RECEIVED),
    subtotalPesewas = order.subtotalPesewas,
    deliveryFeePesewas = order.deliveryFeePesewas,
    totalPesewas = order.totalPesewas,
    createdAtMillis = order.createdAtMillis,
    items = items.map { item ->
        OrderItemSummary(
            name = item.name,
            portionLabel = item.portionLabel,
            spiceLabel = item.spiceLabel,
            addOnsSummary = item.addOnsSummary,
            specialInstructions = item.specialInstructions,
            quantity = item.quantity,
            unitPricePesewas = item.unitPricePesewas,
            lineTotalPesewas = item.lineTotalPesewas,
        )
    },
)

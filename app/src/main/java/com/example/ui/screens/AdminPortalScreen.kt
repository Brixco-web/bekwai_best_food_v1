package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FulfillmentType
import com.example.data.MenuItem
import com.example.data.OrderRecord
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.data.UserProfile
import com.example.data.formatDisplayPhone
import com.example.data.formatGhc
import com.example.data.formatRelativeTime
import com.example.data.resolveDishDrawable
import com.example.ui.AdminOrderFilter
import com.example.ui.AdminTab
import com.example.ui.components.BrandAssetImage
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.StatusPill
import com.example.ui.components.paymentBadgeColors
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDarker
import com.example.ui.theme.BrandGreenDeep
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.CanvasCream
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.ChiliRedSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusBlue
import com.example.ui.theme.StatusBlueSoft
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TurmericGoldSoft

@Composable
fun AdminPortalScreen(
    currentAdmin: UserProfile?,
    authError: String?,
    activeTab: AdminTab,
    orderFilter: AdminOrderFilter,
    allOrders: List<OrderRecord>,
    filteredOrders: List<OrderRecord>,
    menuItems: List<MenuItem>,
    onBackToStorefront: () -> Unit,
    onSignIn: (phone: String, password: String) -> Unit,
    onClearError: () -> Unit,
    onSignOut: () -> Unit,
    onSelectTab: (AdminTab) -> Unit,
    onSelectFilter: (AdminOrderFilter) -> Unit,
    onConfirmPayment: (OrderRecord) -> Unit,
    onAdvanceStatus: (OrderRecord) -> Unit,
    onCancelOrder: (OrderRecord) -> Unit,
    onToggleDishStock: (MenuItem, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (currentAdmin == null) {
        AdminSignInGate(
            authError = authError,
            onBack = onBackToStorefront,
            onSignIn = onSignIn,
            onClearError = onClearError,
            modifier = modifier,
        )
    } else {
        KitchenDashboard(
            activeTab = activeTab,
            orderFilter = orderFilter,
            allOrders = allOrders,
            filteredOrders = filteredOrders,
            menuItems = menuItems,
            onBackToStorefront = onBackToStorefront,
            onSignOut = onSignOut,
            onSelectTab = onSelectTab,
            onSelectFilter = onSelectFilter,
            onConfirmPayment = onConfirmPayment,
            onAdvanceStatus = onAdvanceStatus,
            onCancelOrder = onCancelOrder,
            onToggleDishStock = onToggleDishStock,
            modifier = modifier,
        )
    }
}

@Composable
private fun AdminSignInGate(
    authError: String?,
    onBack: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onClearError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(BrandGreenDarker, BrandGreenDeep, CanvasCream),
                    startY = 0f,
                    endY = 950f,
                ),
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .testTag("admin_gate_back_button"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.action_back_to_menu),
                tint = Color.White,
            )
        }

        Surface(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .widthIn(max = 440.dp),
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            shadowElevation = 10.dp,
            border = BorderStroke(1.dp, DividerLight),
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BrandLogoMark(size = 56.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkDark,
                )
                Text(
                    text = "Kitchen & Admin Portal",
                    style = MaterialTheme.typography.titleSmall,
                    color = BrandGreenDeep,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = InkMuted,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "Authorized managers only",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        onClearError()
                    },
                    label = { Text("Phone / Username") },
                    placeholder = { Text("0590000000") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_phone_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandGreen,
                        unfocusedBorderColor = DividerLight,
                    ),
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        onClearError()
                    },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = InkMuted,
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_password_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandGreen,
                        unfocusedBorderColor = DividerLight,
                    ),
                )

                authError?.let { error ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = ChiliRedSoft,
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ChiliRed,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = { onSignIn(phone, password) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("admin_sign_in_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                ) {
                    Text(
                        text = "Sign In to Dashboard",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceMuted,
                ) {
                    Text(
                        text = "Protected session · Demo: 0590000000 / bekwai2025",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                        ),
                        color = InkMuted,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun KitchenDashboard(
    activeTab: AdminTab,
    orderFilter: AdminOrderFilter,
    allOrders: List<OrderRecord>,
    filteredOrders: List<OrderRecord>,
    menuItems: List<MenuItem>,
    onBackToStorefront: () -> Unit,
    onSignOut: () -> Unit,
    onSelectTab: (AdminTab) -> Unit,
    onSelectFilter: (AdminOrderFilter) -> Unit,
    onConfirmPayment: (OrderRecord) -> Unit,
    onAdvanceStatus: (OrderRecord) -> Unit,
    onCancelOrder: (OrderRecord) -> Unit,
    onToggleDishStock: (MenuItem, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeCount = allOrders.count { it.isActive }
    val completedCount = allOrders.count { it.status == OrderStatus.COMPLETED }
    val nonCancelled = allOrders.filter { it.status != OrderStatus.CANCELLED }
    val todaySalesPesewas = nonCancelled.sumOf { it.totalPesewas }
    val avgOrderPesewas = if (nonCancelled.isNotEmpty()) todaySalesPesewas / nonCancelled.size else 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasCream)
            .navigationBarsPadding(),
    ) {
        // Dark Green Kitchen Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = BrandGreenDeep,
            shadowElevation = 4.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    IconButton(
                        onClick = onBackToStorefront,
                        modifier = Modifier.testTag("admin_back_to_store"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to storefront",
                            tint = Color.White,
                        )
                    }
                    BrandLogoMark(size = 32.dp)
                    Column {
                        Text(
                            text = "KITCHEN PORTAL",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                            ),
                            color = Color.White,
                            maxLines = 1,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            PulsingLiveDot()
                            Text(
                                text = "Live sync enabled",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onSignOut,
                    modifier = Modifier.testTag("admin_sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = stringResource(R.string.action_sign_out),
                        tint = Color.White,
                    )
                }
            }
        }

        // Tabs Row
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CardWhite,
            shadowElevation = 1.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AdminTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(role = Role.Tab) { onSelectTab(tab) }
                            .testTag("admin_tab_${tab.name.lowercase()}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) BrandGreen else SurfaceMuted,
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = if (tab == AdminTab.ORDERS_QUEUE) {
                                    Icons.Rounded.ReceiptLong
                                } else {
                                    Icons.Rounded.Inventory2
                                },
                                contentDescription = null,
                                tint = if (selected) Color.White else InkMuted,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else InkDark,
                            )
                        }
                    }
                }
            }
        }

        if (activeTab == AdminTab.ORDERS_QUEUE) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // KPI Strip (2x2 clean grid)
                item(key = "kpis") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            KpiCard(
                                label = "Today Sales",
                                value = formatGhc(todaySalesPesewas),
                                accentColor = BrandGreenDeep,
                                modifier = Modifier.weight(1f),
                            )
                            KpiCard(
                                label = "Active",
                                value = "$activeCount ${if (activeCount == 1) "Order" else "Orders"}",
                                accentColor = StatusBlue,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            KpiCard(
                                label = "Completed",
                                value = "$completedCount ${if (completedCount == 1) "Order" else "Orders"}",
                                accentColor = BrandGreen,
                                modifier = Modifier.weight(1f),
                            )
                            KpiCard(
                                label = "Avg Order",
                                value = formatGhc(avgOrderPesewas),
                                accentColor = InkDark,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Filter Pills
                item(key = "order_filters") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val counts = mapOf(
                            AdminOrderFilter.ALL to allOrders.size,
                            AdminOrderFilter.ACTIVE to activeCount,
                            AdminOrderFilter.COMPLETED to completedCount,
                        )
                        AdminOrderFilter.entries.forEach { filter ->
                            val selected = filter == orderFilter
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(role = Role.Tab) { onSelectFilter(filter) }
                                    .testTag("admin_filter_${filter.name.lowercase()}"),
                                shape = RoundedCornerShape(50),
                                color = if (selected) InkDark else CardWhite,
                                border = BorderStroke(1.dp, if (selected) InkDark else DividerLight),
                            ) {
                                Text(
                                    text = "${filter.label} · ${counts[filter] ?: 0}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) Color.White else InkDark,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                )
                            }
                        }
                    }
                }

                if (filteredOrders.isEmpty()) {
                    item(key = "empty_orders") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = CardWhite,
                            border = BorderStroke(1.dp, DividerLight),
                        ) {
                            Box(
                                modifier = Modifier.padding(28.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "No orders in this filter yet.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                )
                            }
                        }
                    }
                } else {
                    items(filteredOrders, key = { it.code }) { order ->
                        AdminOrderCard(
                            order = order,
                            onConfirmPayment = { onConfirmPayment(order) },
                            onAdvanceStatus = { onAdvanceStatus(order) },
                            onCancel = { onCancelOrder(order) },
                        )
                    }
                }
            }
        } else {
            // Menu Stock Tab
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "stock_tip") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = BrandGreenSoft,
                        border = BorderStroke(1.dp, BrandGreen.copy(alpha = 0.25f)),
                    ) {
                        Text(
                            text = "Toggle dishes In Stock or Sold Out. Changes sync instantly to the customer storefront.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = BrandGreenDeep,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                items(menuItems, key = { "stock_${it.id}" }) { dish ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, DividerLight),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BrandAssetImage(
                                resId = resolveDishDrawable(dish.imageKey),
                                contentDescription = dish.name,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dish.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = InkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${dish.category.label} · ${formatGhc(dish.pricePesewas)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Switch(
                                    checked = dish.isInStock,
                                    onCheckedChange = { checked -> onToggleDishStock(dish, checked) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = BrandGreen,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = ChiliRed,
                                        uncheckedBorderColor = ChiliRed,
                                    ),
                                    modifier = Modifier.testTag("stock_switch_${dish.id}"),
                                )
                                Text(
                                    text = if (dish.isInStock) "In Stock" else "Sold Out",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (dish.isInStock) BrandGreenDeep else ChiliRed,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, DividerLight),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AdminOrderCard(
    order: OrderRecord,
    onConfirmPayment: () -> Unit,
    onAdvanceStatus: () -> Unit,
    onCancel: () -> Unit,
) {
    val (payBg, payFg) = paymentBadgeColors(
        isPaid = order.paymentStatus == PaymentStatus.PAID,
        isMomoPending = order.paymentStatus == PaymentStatus.PENDING,
    )
    val nextAction = order.nextActionLabel()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("admin_order_card_${order.code}"),
        shape = RoundedCornerShape(18.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, DividerLight),
        shadowElevation = 1.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "#${order.code} · ${formatRelativeTime(order.createdAtMillis)}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = InkDark,
                )
                StatusPill(
                    text = order.fulfillmentType.label.uppercase(),
                    containerColor = if (order.fulfillmentType == FulfillmentType.DELIVERY) StatusBlueSoft else TurmericGoldSoft,
                    contentColor = if (order.fulfillmentType == FulfillmentType.DELIVERY) StatusBlue else InkDark,
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatusPill(
                    text = order.paymentBadgeText,
                    containerColor = payBg,
                    contentColor = payFg,
                )
                StatusPill(
                    text = order.status.label,
                    containerColor = when (order.status) {
                        OrderStatus.COMPLETED -> BrandGreenSoft
                        OrderStatus.CANCELLED -> ChiliRedSoft
                        else -> SurfaceMuted
                    },
                    contentColor = when (order.status) {
                        OrderStatus.COMPLETED -> BrandGreenDeep
                        OrderStatus.CANCELLED -> ChiliRed
                        else -> InkDark
                    },
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = listOfNotNull(
                    order.customerName,
                    formatDisplayPhone(order.customerPhone),
                    order.zoneName,
                ).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = InkDark,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = order.formatItemsBrief(),
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatGhc(order.totalPesewas),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrandGreenDeep,
                )
            }

            if (order.isActive) {
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = DividerLight)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (order.paymentStatus == PaymentStatus.PENDING) {
                        OutlinedButton(
                            onClick = onConfirmPayment,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BrandGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("admin_confirm_pay_${order.code}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = BrandGreenDeep,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Confirm Paid",
                                style = MaterialTheme.typography.labelSmall,
                                color = BrandGreenDeep,
                            )
                        }
                    }

                    if (nextAction != null) {
                        Button(
                            onClick = onAdvanceStatus,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_advance_${order.code}"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = nextAction,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onCancel,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ChiliRed.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("admin_cancel_${order.code}"),
                    ) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelSmall,
                            color = ChiliRed,
                        )
                    }
                }
            }
        }
    }
}

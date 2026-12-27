package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.CartItem
import com.example.data.DELIVERY_ZONES
import com.example.data.FulfillmentType
import com.example.data.MoMoNetwork
import com.example.data.PaymentMethod
import com.example.data.formatGhc
import com.example.ui.CheckoutFormState
import com.example.ui.theme.AtBlue
import com.example.ui.theme.BrandGreen
import com.example.ui.theme.BrandGreenDeep
import com.example.ui.theme.BrandGreenSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.ChiliRed
import com.example.ui.theme.ChiliRedSoft
import com.example.ui.theme.DividerLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkMuted
import com.example.ui.theme.MtnYellow
import com.example.ui.theme.MtnYellowDark
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TelecelRed
import com.example.ui.theme.TurmericGoldSoft

private enum class CartStep { REVIEW, CHECKOUT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartCheckoutSheet(
    cartItems: List<CartItem>,
    form: CheckoutFormState,
    onDismiss: () -> Unit,
    onUpdateQuantity: (cartItemId: String, delta: Int) -> Unit,
    onUpdateForm: ((CheckoutFormState) -> CheckoutFormState) -> Unit,
    onSubmitOrder: (simulateMomoPaid: Boolean) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var step by remember { mutableStateOf(CartStep.REVIEW) }
    var showZoneMenu by remember { mutableStateOf(false) }
    var showMomoPromptDialog by remember { mutableStateOf(false) }

    val totalItemCount = cartItems.sumOf { it.quantity }
    val subtotalPesewas = cartItems.sumOf { it.lineTotalPesewas }
    val deliveryFeePesewas = if (form.fulfillmentType == FulfillmentType.DELIVERY) {
        form.selectedZone.feePesewas
    } else 0
    val grandTotalPesewas = subtotalPesewas + deliveryFeePesewas

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CardWhite,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (step == CartStep.CHECKOUT && cartItems.isNotEmpty()) {
                        IconButton(
                            onClick = { step = CartStep.REVIEW },
                            modifier = Modifier.testTag("cart_back_to_review"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to cart review",
                                tint = InkDark,
                            )
                        }
                    }
                    Column(modifier = Modifier.padding(start = if (step == CartStep.REVIEW) 6.dp else 0.dp)) {
                        Text(
                            text = if (step == CartStep.REVIEW) {
                                "Your Order ($totalItemCount ${if (totalItemCount == 1) "item" else "items"})"
                            } else {
                                "Delivery & Payment"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = InkDark,
                        )
                        if (cartItems.isNotEmpty()) {
                            Text(
                                text = if (step == CartStep.REVIEW) "Step 1 of 2 · Review items" else "Step 2 of 2 · Checkout",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                            )
                        }
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cart_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = InkDark,
                    )
                }
            }

            HorizontalDivider(color = DividerLight)

            if (cartItems.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = BrandGreenSoft,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = null,
                                tint = BrandGreen,
                                modifier = Modifier.size(34.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Your bag is empty",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkDark,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Add steaming Check-Check, fried rice, or chilled sobolo to start your order.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    ) {
                        Text("Browse Menu")
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    // Fulfillment Toggle
                    FulfillmentToggle(
                        selected = form.fulfillmentType,
                        onSelect = { type ->
                            onUpdateForm { it.copy(fulfillmentType = type) }
                        },
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (step == CartStep.REVIEW) {
                        Text(
                            text = "ITEMS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = InkMuted,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            cartItems.forEach { item ->
                                CartLineItemCard(
                                    item = item,
                                    onDecrease = { onUpdateQuantity(item.cartItemId, -1) },
                                    onIncrease = { onUpdateQuantity(item.cartItemId, +1) },
                                )
                            }
                        }
                    } else {
                        // Customer Details
                        Text(
                            text = "CUSTOMER DETAILS (Guest or Auto-filled)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = InkMuted,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = form.customerName,
                            onValueChange = { value -> onUpdateForm { it.copy(customerName = value) } },
                            label = { Text("Full Name") },
                            placeholder = { Text("e.g. Ama Boateng") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandGreen,
                                unfocusedBorderColor = DividerLight,
                            ),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = form.customerPhone,
                            onValueChange = { value ->
                                onUpdateForm {
                                    it.copy(
                                        customerPhone = value,
                                        momoNumber = if (it.momoNumber.isBlank() || it.momoNumber == it.customerPhone) value else it.momoNumber,
                                    )
                                }
                            },
                            label = { Text("Phone Number") },
                            placeholder = { Text("059 456 4439") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input"),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = BrandGreen,
                                unfocusedBorderColor = DividerLight,
                            ),
                        )

                        AnimatedVisibility(visible = form.fulfillmentType == FulfillmentType.DELIVERY) {
                            Column {
                                Spacer(modifier = Modifier.height(10.dp))
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { showZoneMenu = true }
                                            .testTag("checkout_zone_selector"),
                                        shape = RoundedCornerShape(14.dp),
                                        color = SurfaceMuted.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, DividerLight),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "Delivery Zone",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = InkMuted,
                                                )
                                                Text(
                                                    text = "${form.selectedZone.name} (${formatGhc(form.selectedZone.feePesewas)} · ${form.selectedZone.etaLabel})",
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    color = InkDark,
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = "Choose delivery zone",
                                                tint = InkMuted,
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showZoneMenu,
                                        onDismissRequest = { showZoneMenu = false },
                                    ) {
                                        DELIVERY_ZONES.forEach { zone ->
                                            DropdownMenuItem(
                                                text = {
                                                    Text("${zone.name} (${formatGhc(zone.feePesewas)} · ${zone.etaLabel})")
                                                },
                                                onClick = {
                                                    onUpdateForm { it.copy(selectedZone = zone) }
                                                    showZoneMenu = false
                                                },
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = form.landmark,
                                    onValueChange = { value -> onUpdateForm { it.copy(landmark = value) } },
                                    label = { Text("Landmark / Directions") },
                                    placeholder = { Text("Near Bekwai Roundabout") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("checkout_landmark_input"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandGreen,
                                        unfocusedBorderColor = DividerLight,
                                    ),
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "PAYMENT METHOD",
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = InkMuted,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        // MoMo Option
                        PaymentOptionCard(
                            selected = form.paymentMethod == PaymentMethod.MOMO,
                            title = PaymentMethod.MOMO.label,
                            subtitle = "Instant prompt simulation in demo mode",
                            icon = Icons.Rounded.PhoneAndroid,
                            onClick = { onUpdateForm { it.copy(paymentMethod = PaymentMethod.MOMO) } },
                            testTag = "payment_option_momo",
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MoMoNetwork.entries.forEach { net ->
                                    val netSelected = form.momoNetwork == net
                                    val (bg, fg) = when (net) {
                                        MoMoNetwork.MTN ->
                                            (if (netSelected) MtnYellow else CardWhite) to (if (netSelected) InkDark else MtnYellowDark)
                                        MoMoNetwork.TELECEL ->
                                            (if (netSelected) TelecelRed else CardWhite) to (if (netSelected) Color.White else TelecelRed)
                                        MoMoNetwork.AT_MONEY ->
                                            (if (netSelected) AtBlue else CardWhite) to (if (netSelected) Color.White else AtBlue)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(role = Role.RadioButton) {
                                                onUpdateForm { it.copy(momoNetwork = net) }
                                            }
                                            .testTag("momo_network_${net.name.lowercase()}"),
                                        shape = RoundedCornerShape(10.dp),
                                        color = bg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (netSelected) bg else DividerLight,
                                        ),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = net.shortLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                                color = fg,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = form.momoNumber,
                                onValueChange = { value -> onUpdateForm { it.copy(momoNumber = value) } },
                                label = { Text("${form.momoNetwork.shortLabel} MoMo Number") },
                                placeholder = { Text("059 456 4439") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("checkout_momo_number_input"),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = CardWhite,
                                    unfocusedContainerColor = CardWhite,
                                    focusedBorderColor = BrandGreen,
                                    unfocusedBorderColor = DividerLight,
                                ),
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        PaymentOptionCard(
                            selected = form.paymentMethod == PaymentMethod.CASH_ON_DELIVERY,
                            title = PaymentMethod.CASH_ON_DELIVERY.label,
                            subtitle = if (form.fulfillmentType == FulfillmentType.PICKUP) {
                                "Pay cash or MoMo when picking up at counter"
                            } else {
                                "Pay our rider when your hot food arrives"
                            },
                            icon = Icons.Rounded.Payments,
                            onClick = { onUpdateForm { it.copy(paymentMethod = PaymentMethod.CASH_ON_DELIVERY) } },
                            testTag = "payment_option_cash",
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        PaymentOptionCard(
                            selected = form.paymentMethod == PaymentMethod.BANK_TRANSFER,
                            title = PaymentMethod.BANK_TRANSFER.label,
                            subtitle = "Use your order code (BBF-XXXX) as transfer reference",
                            icon = Icons.Rounded.AccountBalance,
                            onClick = { onUpdateForm { it.copy(paymentMethod = PaymentMethod.BANK_TRANSFER) } },
                            testTag = "payment_option_bank",
                        )
                    }

                    form.errorMessage?.let { error ->
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ChiliRedSoft,
                        ) {
                            Text(
                                text = error,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = ChiliRed,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = DividerLight)
                    Spacer(modifier = Modifier.height(12.dp))

                    PriceRow("Subtotal", formatGhc(subtotalPesewas))
                    Spacer(modifier = Modifier.height(6.dp))
                    PriceRow(
                        label = if (form.fulfillmentType == FulfillmentType.PICKUP) {
                            "Pickup"
                        } else {
                            "Delivery (${form.selectedZone.name})"
                        },
                        value = if (deliveryFeePesewas == 0) "Free" else formatGhc(deliveryFeePesewas),
                        valueColor = if (deliveryFeePesewas == 0) BrandGreenDeep else InkDark,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = DividerLight)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "TOTAL",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = InkDark,
                        )
                        Text(
                            text = formatGhc(grandTotalPesewas),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = BrandGreenDeep,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Bottom Action CTA
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = CardWhite,
                    shadowElevation = 6.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Button(
                            onClick = {
                                if (step == CartStep.REVIEW) {
                                    step = CartStep.CHECKOUT
                                } else {
                                    if (form.paymentMethod == PaymentMethod.MOMO) {
                                        showMomoPromptDialog = true
                                    } else {
                                        onSubmitOrder(false)
                                    }
                                }
                            },
                            enabled = !form.isSubmitting,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag(if (step == CartStep.REVIEW) "proceed_to_checkout_button" else "place_order_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                        ) {
                            if (form.isSubmitting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.5.dp,
                                )
                            } else {
                                Text(
                                    text = if (step == CartStep.REVIEW) {
                                        "Continue to Checkout · ${formatGhc(grandTotalPesewas)}"
                                    } else {
                                        "${stringResource(R.string.action_place_order)} · ${formatGhc(grandTotalPesewas)}"
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMomoPromptDialog) {
        AlertDialog(
            onDismissRequest = { showMomoPromptDialog = false },
            containerColor = CardWhite,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = null,
                    tint = BrandGreen,
                    modifier = Modifier.size(32.dp),
                )
            },
            title = {
                Text(
                    text = "Simulated ${form.momoNetwork.shortLabel} MoMo Prompt",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkDark,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = TurmericGoldSoft,
                    ) {
                        Text(
                            text = "Demo Mode · No real money will be charged.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MtnYellowDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                    Text(
                        text = "Authorize ${formatGhc(grandTotalPesewas)} to Bekwai Best Food from ${form.momoNumber.ifBlank { form.customerPhone }}?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showMomoPromptDialog = false
                        onSubmitOrder(true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    modifier = Modifier.testTag("momo_confirm_paid_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Simulate Paid")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        showMomoPromptDialog = false
                        onSubmitOrder(false)
                    },
                    modifier = Modifier.testTag("momo_place_pending_button"),
                ) {
                    Text("Pay Later (Pending)", color = InkDark)
                }
            },
        )
    }
}

@Composable
private fun FulfillmentToggle(
    selected: FulfillmentType,
    onSelect: (FulfillmentType) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMuted,
        border = BorderStroke(1.dp, DividerLight),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
        ) {
            listOf(
                FulfillmentType.DELIVERY to "Delivery",
                FulfillmentType.PICKUP to "Pickup (Free)",
            ).forEach { (type, label) ->
                val active = selected == type
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(11.dp))
                        .clickable(role = Role.Tab) { onSelect(type) }
                        .testTag("fulfillment_${type.name.lowercase()}"),
                    shape = RoundedCornerShape(11.dp),
                    color = if (active) CardWhite else Color.Transparent,
                    shadowElevation = if (active) 2.dp else 0.dp,
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (type == FulfillmentType.DELIVERY) {
                                Icons.Rounded.DeliveryDining
                            } else {
                                Icons.Rounded.Storefront
                            },
                            contentDescription = null,
                            tint = if (active) BrandGreenDeep else InkMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) BrandGreenDeep else InkMuted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartLineItemCard(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SurfaceMuted.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, DividerLight),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    val portionSuffix = if (item.menuItem.allowsPortions && item.portionSize.label != "Regular") {
                        " (${item.portionSize.label})"
                    } else ""
                    Text(
                        text = "${item.quantity}x ${item.menuItem.name}$portionSuffix",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkDark,
                    )
                    if (item.summaryLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = item.summaryLine,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = formatGhc(item.lineTotalPesewas),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = BrandGreenDeep,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, DividerLight),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDecrease,
                            modifier = Modifier.testTag("cart_minus_${item.cartItemId}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_qty),
                                tint = InkDark,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Text(
                            text = item.quantity.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = InkDark,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                        IconButton(
                            onClick = onIncrease,
                            modifier = Modifier.testTag("cart_plus_${item.cartItemId}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_increase_qty),
                                tint = BrandGreenDeep,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaymentOptionCard(
    selected: Boolean,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    extraContent: @Composable (() -> Unit)? = null,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) BrandGreenSoft else CardWhite,
        border = BorderStroke(1.5.dp, if (selected) BrandGreen else DividerLight),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selected,
                    onClick = onClick,
                    colors = RadioButtonDefaults.colors(selectedColor = BrandGreen),
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) BrandGreenDeep else InkMuted,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = InkDark,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                    )
                }
            }
            if (selected && extraContent != null) {
                extraContent()
            }
        }
    }
}

@Composable
private fun PriceRow(
    label: String,
    value: String,
    valueColor: Color = InkDark,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = InkMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
        )
    }
}

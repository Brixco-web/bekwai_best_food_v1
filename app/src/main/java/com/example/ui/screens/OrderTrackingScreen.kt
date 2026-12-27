package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeliveryDining
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FulfillmentType
import com.example.data.OrderRecord
import com.example.data.OrderStatus
import com.example.data.PaymentStatus
import com.example.data.formatDisplayPhone
import com.example.data.formatGhc
import com.example.data.formatRelativeTime
import com.example.ui.components.PulsingLiveDot
import com.example.ui.components.StatusPill
import com.example.ui.components.paymentBadgeColors
import com.example.ui.theme.BrandGreen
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
import com.example.ui.theme.SurfaceMuted
import com.example.ui.theme.TurmericGold
import com.example.ui.theme.TurmericGoldDark
import com.example.ui.theme.TurmericGoldSoft
import com.example.ui.theme.WhatsAppGreen

@Composable
fun OrderTrackingScreen(
    trackedCode: String,
    order: OrderRecord?,
    recentCodes: List<String>,
    onBackClick: () -> Unit,
    onLookupCode: (String) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var codeInput by remember(trackedCode) { mutableStateOf(trackedCode) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CanvasCream)
            .navigationBarsPadding(),
    ) {
        // Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = CardWhite,
            shadowElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.testTag("track_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back_to_menu),
                            tint = InkDark,
                        )
                    }
                    Column {
                        Text(
                            text = "Track Order",
                            style = MaterialTheme.typography.titleLarge,
                            color = InkDark,
                        )
                        Text(
                            text = "Order #$trackedCode",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                            ),
                            color = BrandGreenDeep,
                        )
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("track_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.action_refresh),
                        tint = BrandGreenDeep,
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Lookup Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, DividerLight),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = codeInput,
                                onValueChange = { codeInput = it.uppercase() },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("track_code_input"),
                                placeholder = { Text("Enter code e.g. BBF-1042") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = BrandGreen,
                                    unfocusedBorderColor = DividerLight,
                                ),
                            )
                            Button(
                                onClick = { onLookupCode(codeInput) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("track_lookup_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Lookup order",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        if (recentCodes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                recentCodes.forEach { code ->
                                    val selected = code == trackedCode
                                    Surface(
                                        onClick = {
                                            codeInput = code
                                            onLookupCode(code)
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) BrandGreenSoft else SurfaceMuted,
                                        border = BorderStroke(1.dp, if (selected) BrandGreen else DividerLight),
                                    ) {
                                        Text(
                                            text = "#$code",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                            ),
                                            color = if (selected) BrandGreenDeep else InkMuted,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (order == null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, DividerLight),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = InkMuted,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Order #$trackedCode not found",
                                style = MaterialTheme.typography.titleMedium,
                                color = InkDark,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Check your order code (e.g. BBF-1042) and tap search.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    // Status Card
                    val isCancelled = order.status == OrderStatus.CANCELLED
                    val (payBg, payFg) = paymentBadgeColors(
                        isPaid = order.paymentStatus == PaymentStatus.PAID,
                        isMomoPending = order.paymentStatus == PaymentStatus.PENDING,
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, DividerLight),
                        shadowElevation = 2.dp,
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        if (isCancelled) {
                                            Icon(
                                                imageVector = Icons.Rounded.Cancel,
                                                contentDescription = null,
                                                tint = ChiliRed,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        } else if (order.status != OrderStatus.COMPLETED) {
                                            PulsingLiveDot(color = BrandGreen, size = 10.dp)
                                        }
                                        Text(
                                            text = if (order.status == OrderStatus.OUT_FOR_DELIVERY &&
                                                order.fulfillmentType == FulfillmentType.PICKUP
                                            ) {
                                                "Ready for Pickup"
                                            } else {
                                                order.status.customerHeadline
                                            },
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = if (isCancelled) ChiliRed else InkDark,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Placed ${formatRelativeTime(order.createdAtMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isCancelled) ChiliRedSoft else TurmericGoldSoft,
                                ) {
                                    Text(
                                        text = if (isCancelled) "Cancelled" else "Est. ${order.etaLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isCancelled) ChiliRed else TurmericGoldDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StatusPill(
                                    text = order.paymentBadgeText,
                                    containerColor = payBg,
                                    contentColor = payFg,
                                )
                                Text(
                                    text = "Ref: ${order.paymentRef}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                    ),
                                    color = InkMuted,
                                )
                            }

                            if (!isCancelled) {
                                Spacer(modifier = Modifier.height(20.dp))
                                OrderProgressStepper(
                                    currentStatus = order.status,
                                    fulfillmentType = order.fulfillmentType,
                                )
                            }
                        }
                    }

                    // Delivery Details Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, DividerLight),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (order.fulfillmentType == FulfillmentType.PICKUP) {
                                    "PICKUP DETAILS"
                                } else {
                                    "DELIVERY DETAILS"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = InkMuted,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.size(38.dp),
                                    shape = CircleShape,
                                    color = BrandGreenSoft,
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (order.fulfillmentType == FulfillmentType.PICKUP) {
                                                Icons.Rounded.Storefront
                                            } else {
                                                Icons.Rounded.LocationOn
                                            },
                                            contentDescription = null,
                                            tint = BrandGreenDeep,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "${order.customerName} · ${formatDisplayPhone(order.customerPhone)}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = InkDark,
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    val locText = if (order.fulfillmentType == FulfillmentType.PICKUP) {
                                        "Ashanti Bekwai Kitchen Counter"
                                    } else {
                                        listOfNotNull(order.zoneName, order.landmark).joinToString(" — ")
                                    }
                                    Text(
                                        text = locText,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = InkMuted,
                                    )
                                }
                            }
                        }
                    }

                    // Receipt Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, DividerLight),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "RECEIPT",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    letterSpacing = 0.8.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = InkMuted,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            order.items.forEach { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        val portion = if (!item.portionLabel.isNullOrBlank() && item.portionLabel != "Regular") {
                                            " (${item.portionLabel})"
                                        } else ""
                                        Text(
                                            text = "${item.quantity}x ${item.name}$portion",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = InkDark,
                                        )
                                        val detail = listOfNotNull(
                                            item.spiceLabel,
                                            item.addOnsSummary.takeIf { it.isNotBlank() },
                                        ).joinToString(" · ")
                                        if (detail.isNotBlank()) {
                                            Text(
                                                text = detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = InkMuted,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = formatGhc(item.lineTotalPesewas),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = InkDark,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = DividerLight)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("Delivery Fee", style = MaterialTheme.typography.bodyMedium, color = InkMuted)
                                Text(
                                    text = if (order.deliveryFeePesewas == 0) "Free" else formatGhc(order.deliveryFeePesewas),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkDark,
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (order.paymentStatus == PaymentStatus.PAID) "TOTAL PAID" else "TOTAL DUE",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = InkDark,
                                )
                                Text(
                                    text = formatGhc(order.totalPesewas),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                    color = BrandGreenDeep,
                                )
                            }
                        }
                    }

                    // WhatsApp Share Order Summary Button
                    Button(
                        onClick = {
                            val summary = buildString {
                                append("Bekwai Best Food Order #${order.code}\n")
                                append("Name: ${order.customerName} (${formatDisplayPhone(order.customerPhone)})\n")
                                append("Type: ${order.fulfillmentType.label}\n")
                                if (order.fulfillmentType == FulfillmentType.DELIVERY) {
                                    append("Location: ${order.zoneName} - ${order.landmark}\n")
                                }
                                append("Items:\n")
                                order.items.forEach { item ->
                                    append("- ${item.quantity}x ${item.name} (${formatGhc(item.lineTotalPesewas)})\n")
                                }
                                append("Total: ${formatGhc(order.totalPesewas)} (${order.paymentBadgeText})")
                            }
                            val url = "https://wa.me/233594564439?text=${Uri.encode(summary)}"
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("track_whatsapp_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Chat,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Send Order Summary on WhatsApp",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderProgressStepper(
    currentStatus: OrderStatus,
    fulfillmentType: FulfillmentType,
) {
    val steps = listOf(
        OrderStatus.RECEIVED to "Received",
        OrderStatus.PREPARING to "Preparing",
        OrderStatus.OUT_FOR_DELIVERY to if (fulfillmentType == FulfillmentType.PICKUP) "Ready" else "On Way",
        OrderStatus.COMPLETED to "Completed",
    )
    val currentIndex = steps.indexOfFirst { it.first == currentStatus }.coerceAtLeast(0)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        steps.forEachIndexed { index, (_, label) ->
            val isCompleted = index < currentIndex || currentStatus == OrderStatus.COMPLETED
            val isCurrent = index == currentIndex && currentStatus != OrderStatus.COMPLETED

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.width(64.dp),
            ) {
                Surface(
                    modifier = Modifier.size(30.dp),
                    shape = CircleShape,
                    color = when {
                        isCompleted -> BrandGreen
                        isCurrent -> TurmericGold
                        else -> SurfaceMuted
                    },
                    border = if (!isCompleted && !isCurrent) BorderStroke(1.5.dp, DividerLight) else null,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp),
                            )
                        } else if (isCurrent) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(InkDark),
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = when {
                        isCompleted -> BrandGreenDeep
                        isCurrent -> InkDark
                        else -> InkMuted
                    },
                    textAlign = TextAlign.Center,
                )
            }

            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(30.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(
                                if (index < currentIndex) BrandGreen else DividerLight,
                                RoundedCornerShape(2.dp),
                            ),
                    )
                }
            }
        }
    }
}

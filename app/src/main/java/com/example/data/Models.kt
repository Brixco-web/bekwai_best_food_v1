package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import java.util.Locale

enum class MenuCategory(val label: String) {
    ALL("All"),
    FRIED_RICE_COMBOS("Fried Rice Combos"),
    CHECK_CHECK("Check-Check"),
    SIDES("Sides"),
    DRINKS("Drinks"),
}

enum class DishBadge(val label: String) {
    HOT("HOT"),
    BEST("BEST"),
    NEW("NEW"),
}

enum class PortionSize(val label: String, val extraPesewas: Int) {
    REGULAR("Regular", 0),
    LARGE("Large", 1500),
    FAMILY_PACK("Family Pack", 4500),
}

enum class SpiceLevel(val label: String) {
    MILD("Mild"),
    MEDIUM("Medium"),
    EXTRA_HOT("Extra Hot"),
}

data class AddOnOption(
    val id: String,
    val name: String,
    val pricePesewas: Int,
)

val DEFAULT_ADD_ONS = listOf(
    AddOnOption("shito", "Extra Shito", 500),
    AddOnOption("egg", "Boiled / Fried Egg", 600),
    AddOnOption("kelewele", "Sweet Fried Plantain (Kelewele)", 1200),
    AddOnOption("coleslaw", "Fresh Coleslaw", 800),
)

data class DeliveryZone(
    val id: String,
    val name: String,
    val feePesewas: Int,
    val etaLabel: String,
)

val DELIVERY_ZONES = listOf(
    DeliveryZone("central", "Bekwai Central", 1000, "~20 min"),
    DeliveryZone("roundabout", "Bekwai Roundabout / Market", 800, "~15 min"),
    DeliveryZone("zongo", "Zongo / Low Cost", 1200, "~25 min"),
    DeliveryZone("hospital", "Bekwai Municipal Hospital", 1500, "~30 min"),
    DeliveryZone("sda", "SDA / Wesley College Area", 1500, "~30 min"),
    DeliveryZone("kokofu", "Kokofu Junction", 2000, "~35 min"),
)

enum class FulfillmentType(val label: String) {
    DELIVERY("Delivery"),
    PICKUP("Pickup"),
}

enum class PaymentMethod(val label: String) {
    MOMO("Mobile Money (MoMo)"),
    CASH_ON_DELIVERY("Pay on Delivery / Pickup"),
    BANK_TRANSFER("Bank Transfer"),
}

enum class MoMoNetwork(val label: String, val shortLabel: String) {
    MTN("MTN MoMo", "MTN"),
    TELECEL("Telecel Cash", "Telecel"),
    AT_MONEY("AT Money", "AT Money"),
}

enum class PaymentStatus(val label: String) {
    PENDING("PENDING"),
    PAID("PAID"),
}

enum class OrderStatus(val label: String, val customerHeadline: String) {
    RECEIVED("Received", "Order Received"),
    PREPARING("Preparing", "Preparing Your Food"),
    OUT_FOR_DELIVERY("Out for Delivery", "Out for Delivery"),
    COMPLETED("Completed", "Order Completed"),
    CANCELLED("Cancelled", "Order Cancelled"),
}

enum class UserRole {
    CUSTOMER,
    ADMIN,
}

data class MenuItem(
    val id: String,
    val name: String,
    val shortDescription: String,
    val category: MenuCategory,
    val pricePesewas: Int,
    val imageKey: String,
    val badge: DishBadge? = null,
    val isPopular: Boolean = false,
    val isInStock: Boolean = true,
    val allowsSpice: Boolean = true,
    val allowsPortions: Boolean = true,
    val allowsAddOns: Boolean = true,
)

@DrawableRes
fun resolveDishDrawable(imageKey: String): Int = when (imageKey) {
    "checkcheck" -> R.drawable.img_hero_checkcheck
    "assorted" -> R.drawable.img_dish_assorted_rice
    "wings" -> R.drawable.img_dish_wings_combo
    "sobolo" -> R.drawable.img_dish_sobolo_kelewele
    else -> R.drawable.img_hero_checkcheck
}

data class CartItem(
    val cartItemId: String,
    val menuItem: MenuItem,
    val portionSize: PortionSize,
    val spiceLevel: SpiceLevel?,
    val selectedAddOns: List<AddOnOption>,
    val specialInstructions: String,
    val quantity: Int,
) {
    val unitPricePesewas: Int
        get() = menuItem.pricePesewas +
            (if (menuItem.allowsPortions) portionSize.extraPesewas else 0) +
            selectedAddOns.sumOf { it.pricePesewas }

    val lineTotalPesewas: Int
        get() = unitPricePesewas * quantity

    val summaryLine: String
        get() {
            val parts = mutableListOf<String>()
            if (spiceLevel != null && menuItem.allowsSpice) {
                parts.add(spiceLevel.label)
            }
            selectedAddOns.forEach { parts.add("+${it.name.substringBefore(" (")}") }
            if (specialInstructions.isNotBlank()) {
                parts.add("\"${specialInstructions.trim()}\"")
            }
            return parts.joinToString(" · ")
        }
}

data class OrderItemSummary(
    val name: String,
    val portionLabel: String?,
    val spiceLabel: String?,
    val addOnsSummary: String,
    val specialInstructions: String,
    val quantity: Int,
    val unitPricePesewas: Int,
    val lineTotalPesewas: Int,
)

data class OrderRecord(
    val code: String,
    val customerName: String,
    val customerPhone: String,
    val userPhone: String?,
    val fulfillmentType: FulfillmentType,
    val zoneName: String?,
    val landmark: String,
    val etaLabel: String,
    val paymentMethod: PaymentMethod,
    val momoNetwork: MoMoNetwork?,
    val momoNumber: String?,
    val paymentStatus: PaymentStatus,
    val paymentRef: String,
    val status: OrderStatus,
    val subtotalPesewas: Int,
    val deliveryFeePesewas: Int,
    val totalPesewas: Int,
    val createdAtMillis: Long,
    val items: List<OrderItemSummary>,
) {
    val isActive: Boolean
        get() = status != OrderStatus.COMPLETED && status != OrderStatus.CANCELLED

    val paymentBadgeText: String
        get() = when {
            paymentMethod == PaymentMethod.MOMO && paymentStatus == PaymentStatus.PAID ->
                "Paid · ${momoNetwork?.shortLabel ?: "MoMo"} MoMo"
            paymentMethod == PaymentMethod.MOMO && paymentStatus == PaymentStatus.PENDING ->
                "MoMo PENDING"
            paymentMethod == PaymentMethod.BANK_TRANSFER && paymentStatus == PaymentStatus.PAID ->
                "Paid · Bank"
            paymentMethod == PaymentMethod.BANK_TRANSFER ->
                "Bank PENDING"
            paymentStatus == PaymentStatus.PAID ->
                "Paid · Cash"
            else ->
                if (fulfillmentType == FulfillmentType.PICKUP) "Pay on Pickup" else "Pay on Delivery"
        }

    fun nextActionLabel(): String? = when (status) {
        OrderStatus.RECEIVED -> "Start Preparing"
        OrderStatus.PREPARING ->
            if (fulfillmentType == FulfillmentType.PICKUP) "Mark Ready for Pickup"
            else "Out for Delivery"
        OrderStatus.OUT_FOR_DELIVERY -> "Mark Completed"
        OrderStatus.COMPLETED, OrderStatus.CANCELLED -> null
    }

    fun nextStatus(): OrderStatus? = when (status) {
        OrderStatus.RECEIVED -> OrderStatus.PREPARING
        OrderStatus.PREPARING -> OrderStatus.OUT_FOR_DELIVERY
        OrderStatus.OUT_FOR_DELIVERY -> OrderStatus.COMPLETED
        OrderStatus.COMPLETED, OrderStatus.CANCELLED -> null
    }

    fun formatItemsBrief(): String = items.joinToString(", ") { item ->
        val portionSuffix = if (!item.portionLabel.isNullOrBlank() && item.portionLabel != "Regular") {
            " (${item.portionLabel})"
        } else ""
        "${item.quantity}x ${item.name.substringBefore(" &")}$portionSuffix"
    }
}

data class UserProfile(
    val phone: String,
    val name: String,
    val defaultLandmark: String,
    val role: UserRole,
)

fun formatGhc(pesewas: Int): String {
    val amount = pesewas / 100.0
    return String.format(Locale.US, "GH₵ %.2f", amount)
}

fun formatRelativeTime(createdAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val diffMins = ((nowMillis - createdAtMillis).coerceAtLeast(0L)) / 60_000L
    return when {
        diffMins < 1 -> "Just now"
        diffMins < 60 -> "$diffMins min${if (diffMins == 1L) "" else "s"} ago"
        diffMins < 1440 -> {
            val hrs = diffMins / 60
            "$hrs hr${if (hrs == 1L) "" else "s"} ago"
        }
        else -> {
            val days = diffMins / 1440
            "$days day${if (days == 1L) "" else "s"} ago"
        }
    }
}

fun normalizeGhanaPhone(raw: String): String =
    raw.filter { it.isDigit() }

fun formatDisplayPhone(raw: String): String {
    val digits = normalizeGhanaPhone(raw)
    return if (digits.length == 10) {
        "${digits.substring(0, 3)} ${digits.substring(3, 6)} ${digits.substring(6)}"
    } else raw.trim()
}

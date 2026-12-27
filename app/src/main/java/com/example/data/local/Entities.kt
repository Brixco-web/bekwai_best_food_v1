package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortDescription: String,
    val category: String,
    val pricePesewas: Int,
    val imageKey: String,
    val badge: String?,
    val isPopular: Boolean,
    val isInStock: Boolean,
    val allowsSpice: Boolean,
    val allowsPortions: Boolean,
    val allowsAddOns: Boolean,
    val sortOrder: Int,
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val code: String,
    val customerName: String,
    val customerPhone: String,
    val userPhone: String?,
    val fulfillmentType: String,
    val zoneName: String?,
    val landmark: String,
    val etaLabel: String,
    val paymentMethod: String,
    val momoNetwork: String?,
    val momoNumber: String?,
    val paymentStatus: String,
    val paymentRef: String,
    val status: String,
    val subtotalPesewas: Int,
    val deliveryFeePesewas: Int,
    val totalPesewas: Int,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "order_items",
    foreignKeys = [
        ForeignKey(
            entity = OrderEntity::class,
            parentColumns = ["code"],
            childColumns = ["orderCode"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("orderCode")],
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderCode: String,
    val name: String,
    val portionLabel: String?,
    val spiceLabel: String?,
    val addOnsSummary: String,
    val specialInstructions: String,
    val quantity: Int,
    val unitPricePesewas: Int,
    val lineTotalPesewas: Int,
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val phone: String,
    val name: String,
    val defaultLandmark: String,
    val role: String,
    val passwordSalt: String,
    val passwordHash: String,
    val createdAtMillis: Long,
)

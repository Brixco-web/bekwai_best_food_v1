package com.example.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(
        parentColumn = "code",
        entityColumn = "orderCode",
    )
    val items: List<OrderItemEntity>,
)

@Dao
interface MenuItemDao {
    @Query("SELECT * FROM menu_items ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<MenuItemEntity>>

    @Query("SELECT COUNT(*) FROM menu_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MenuItemEntity>)

    @Query("UPDATE menu_items SET isInStock = :inStock WHERE id = :id")
    suspend fun updateStock(id: String, inStock: Boolean)
}

@Dao
interface OrderDao {
    @Transaction
    @Query("SELECT * FROM orders ORDER BY createdAtMillis DESC")
    fun observeAllOrders(): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE code = :code LIMIT 1")
    fun observeOrderByCode(code: String): Flow<OrderWithItems?>

    @Transaction
    @Query("SELECT * FROM orders WHERE userPhone = :phone OR customerPhone = :phone ORDER BY createdAtMillis DESC")
    fun observeOrdersForPhone(phone: String): Flow<List<OrderWithItems>>

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<OrderItemEntity>)

    @Transaction
    suspend fun insertOrderWithItems(order: OrderEntity, items: List<OrderItemEntity>) {
        insertOrder(order)
        insertItems(items)
    }

    @Query("UPDATE orders SET status = :status WHERE code = :code")
    suspend fun updateStatus(code: String, status: String)

    @Query("UPDATE orders SET paymentStatus = :paymentStatus WHERE code = :code")
    suspend fun updatePaymentStatus(code: String, paymentStatus: String)
}

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts WHERE phone = :phone LIMIT 1")
    suspend fun findByPhone(phone: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(account: UserAccountEntity)

    @Query("UPDATE user_accounts SET name = :name, defaultLandmark = :landmark WHERE phone = :phone")
    suspend fun updateProfile(phone: String, name: String, landmark: String)
}

package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MenuItemEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        UserAccountEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class BekwaiDatabase : RoomDatabase() {
    abstract fun menuItemDao(): MenuItemDao
    abstract fun orderDao(): OrderDao
    abstract fun userAccountDao(): UserAccountDao

    companion object {
        @Volatile
        private var INSTANCE: BekwaiDatabase? = null

        fun getInstance(context: Context): BekwaiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BekwaiDatabase::class.java,
                    "bekwai_best_food.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}

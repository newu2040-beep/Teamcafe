package com.example.data

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow

class CafeRepository(context: Context) {
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java, "cafe-db"
    ).build()

    private val productDao = db.productDao()
    private val orderDao = db.orderDao()

    val allProducts: Flow<List<Product>> = productDao.getAllProducts()
    val allOrders: Flow<List<CafeOrder>> = orderDao.getAllOrders()

    suspend fun insertProduct(product: Product) = productDao.insertProduct(product)
    suspend fun deleteProduct(id: Int) = productDao.deleteProduct(id)
    
    suspend fun insertOrder(order: CafeOrder) = orderDao.insertOrder(order)
}

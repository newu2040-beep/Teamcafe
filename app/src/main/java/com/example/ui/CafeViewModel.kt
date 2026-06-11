package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CafeOrder
import com.example.data.CafeRepository
import com.example.data.Product
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CafeViewModel(private val repository: CafeRepository) : ViewModel() {

    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<CafeOrder>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addProduct(name: String, category: String, price: Double) {
        viewModelScope.launch {
            repository.insertProduct(Product(name = name, category = category, price = price))
        }
    }
    
    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            repository.deleteProduct(id)
        }
    }

    fun placeOrder(orderType: String, amount: Double) {
        viewModelScope.launch {
            repository.insertOrder(CafeOrder(orderType = orderType, status = "Completed", totalAmount = amount))
        }
    }
}

class CafeViewModelFactory(private val repository: CafeRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CafeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CafeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Product
import com.example.ui.CafeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PosScreen(viewModel: CafeViewModel) {
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    var currentCart by remember { mutableStateOf<List<Product>>(emptyList()) }
    val cartTotal = currentCart.sumOf { it.price }
    var orderType by remember { mutableStateOf("Dine In") }
    
    var showAddDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth().weight(1f)) {
            // Left: Menu
            Column(modifier = Modifier.weight(2f).padding(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Menu", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(8.dp))
                    OutlinedButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Item")
                    }
                }
                
                if (products.isEmpty()) {
                    Text("No products in menu. Please add some.", modifier = Modifier.padding(16.dp))
                } else {
                    LazyColumn {
                        items(products) { product ->
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(4.dp),
                                onClick = { currentCart = currentCart + product },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(product.name, fontWeight = FontWeight.Bold)
                                        Text(product.category, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("$${product.price}")
                                }
                            }
                        }
                    }
                }
            }

            // Right: Cart
            Column(modifier = Modifier.weight(1.5f).padding(8.dp)) {
                Text("Current Order", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(8.dp))
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    FilterChip(selected = orderType == "Dine In", onClick = { orderType = "Dine In" }, label = { Text("Dine In") })
                    FilterChip(selected = orderType == "Takeaway", onClick = { orderType = "Takeaway" }, label = { Text("Takeaway") })
                }
                
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(currentCart) { item ->
                        Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.name)
                            Text("$${item.price}")
                        }
                    }
                }
                
                Divider()
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total:", fontWeight = FontWeight.Bold)
                    Text("$${"%.2f".format(cartTotal)}", fontWeight = FontWeight.Bold)
                }
                
                Button(
                    onClick = { 
                        if (cartTotal > 0) {
                            viewModel.placeOrder(orderType, cartTotal)
                            currentCart = emptyList()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    enabled = cartTotal > 0
                ) {
                    Text("Checkout")
                }
            }
        }
    }
    
    if (showAddDialog) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Coffee") }
        var price by remember { mutableStateOf("") }
        
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Menu Item") },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") })
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = price.toDoubleOrNull()
                    if (name.isNotBlank() && p != null) {
                        viewModel.addProduct(name, category, p)
                        showAddDialog = false
                    }
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.example.data.CafeRepository
import com.example.ui.CafeViewModel
import com.example.ui.CafeViewModelFactory
import com.example.ui.screens.MainScreen
import com.example.ui.theme.CafeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val repository = CafeRepository(applicationContext)
        val viewModel = ViewModelProvider(this, CafeViewModelFactory(repository))[CafeViewModel::class.java]

        setContent {
            CafeTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(viewModel)
                }
            }
        }
    }
}

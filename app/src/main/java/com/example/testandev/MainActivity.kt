package com.example.testandev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.navigation.compose.rememberNavController
import com.example.testandev.navigation.AppNavHost
import com.example.testandev.ui.theme.TestAnDevTheme
import ui.catalog.CatalogViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CatalogViewModel by viewModels {
        CatalogViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TestAnDevTheme {
                val navController = rememberNavController()
                AppNavHost(
                    navHostController = navController,
                    viewModel = viewModel,
                )
            }
        }
    }
}
package com.example.testandev

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.compose.rememberNavController
import com.example.testandev.navigation.AppNavHost
import com.example.testandev.ui.theme.TestAnDevTheme
import data.FavoritesManager
import data.MovieRepository
import ui.catalog.CatalogViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CatalogViewModel by viewModels {
        object: ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = MovieRepository(applicationContext);
                val favoriteManager = FavoritesManager(applicationContext);
                @Suppress("UNCHECKED_CAST")
                return CatalogViewModel(repository, favoriteManager) as T
            }
        }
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
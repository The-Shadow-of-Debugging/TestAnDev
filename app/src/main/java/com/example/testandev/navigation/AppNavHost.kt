package com.example.testandev.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import domain.FavoritesUiState
import ui.catalog.CatalogScreen
import ui.catalog.CatalogViewModel
import ui.details.DetailScreen
import ui.favorites.FavoritesScreen

@Composable
fun AppNavHost(
    navHostController: NavHostController,
    viewModel: CatalogViewModel,
    ) {
    NavHost(
        navController = navHostController,
        startDestination = Destination.MovieListPage.route,
        modifier = Modifier.fillMaxSize()
    ) {
        composable(Destination.MovieListPage.route) {
            CatalogScreen(
                viewModel,
                onMovieClick = {movieId ->
                navHostController.navigate(Destination.MoviePage.createRoute(movieId))
            },
                onFavoritesClick = {
                    navHostController.navigate(Destination.FavoriteMovieListPage.route)
                })
        }
        composable(
            route = Destination.MoviePage.route,
            arguments = listOf(navArgument("movieId") { type = NavType.IntType })
        ) {backStackEntry ->
            val movieId = backStackEntry.arguments?.getInt("movieId") ?: 0

            DetailScreen(
                movieId = movieId,
                viewModel = viewModel,
                onBackClick = {
                    navHostController.popBackStack()
                }
            )
        }
        composable(Destination.FavoriteMovieListPage.route) {
            val favoriteMovies by viewModel.favorites.collectAsStateWithLifecycle()

            val uiState = favoriteMovies?.let {movies ->
                if (movies.isEmpty()) FavoritesUiState.Empty else FavoritesUiState.Success(movies)
            } ?: FavoritesUiState.Loading

            FavoritesScreen(
                uiState = uiState,
                onMovieClick = {movieId ->
                    navHostController.navigate(Destination.MoviePage.createRoute(movieId))
                },
                onRemoveFavorite = {movie ->
                    viewModel.toggleFavorite(movie)
                },
                onBackClick = {
                    navHostController.popBackStack()
                }
            )
        }
    }
}
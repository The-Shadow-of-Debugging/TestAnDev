package domain

sealed interface FavoritesUiState {
    object Loading: FavoritesUiState
    object Empty: FavoritesUiState
    data class Success(val movies: List<Movie>): FavoritesUiState
}

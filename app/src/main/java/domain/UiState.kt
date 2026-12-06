package domain

sealed interface CatalogUiState {
    object Loading: CatalogUiState
    object Empty: CatalogUiState
    data class Success(val movies: List<Movie>): CatalogUiState
    data class Error(val msg: String): CatalogUiState
}
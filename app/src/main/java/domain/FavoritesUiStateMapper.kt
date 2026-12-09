package domain

fun List<Movie>?.toFavoritesUiState(): FavoritesUiState =
    when {
        this == null -> FavoritesUiState.Loading
        isEmpty() -> FavoritesUiState.Empty
        else -> FavoritesUiState.Success(this)
    }
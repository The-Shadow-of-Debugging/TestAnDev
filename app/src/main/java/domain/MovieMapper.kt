package domain

fun FavoritesUiState.findMovie(movieId: Int): Movie? =
    (this as? FavoritesUiState.Success)?.movies?.find { it.id == movieId }
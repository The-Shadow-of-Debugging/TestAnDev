package com.example.testandev.navigation


sealed class Destination(val route: String) {
    // Страница списка фильмов
    data object MovieListPage: Destination(MOVIE_LIST_ROUTE)
    // Страница с детальной информацией о фильме
    data object MoviePage: Destination(MOVIE_ROUTE) {
        fun createRoute(movieId: Int):String = "movie/$movieId"
    }
    // Страница с избранными фильмами
    data object FavoriteMovieListPage: Destination(FAVORITE_MOVIE_LIST_ROUTE)

    companion object {
        private const val MOVIE_LIST_ROUTE = "movie_list"
        private const val MOVIE_ROUTE = "movie/{movieId}"
        private const val FAVORITE_MOVIE_LIST_ROUTE = "favorite_movie_list"
    }
}
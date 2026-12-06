package data

import android.content.Context
import domain.Movie
import domain.MoviesResponse
import kotlinx.serialization.json.Json

class MovieRepository(
    private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun loadMovies(): List<Movie> {
        val text = context.assets.open("movies.json")
            .bufferedReader()
            .use { it.readText() }

        val response = json.decodeFromString<MoviesResponse>(text)
        return response.movies
    }
}
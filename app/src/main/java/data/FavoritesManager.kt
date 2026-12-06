package data

import android.content.Context
import android.util.Log
import domain.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class FavoritesManager(context: Context) {
    private val prefs = context.getSharedPreferences("favorites_prefs", Context.MODE_PRIVATE)
    private val json = Json {ignoreUnknownKeys = true}
    private val mutex = Mutex()

    private val _favorites = MutableStateFlow<List<Movie>?>(null)
    val favorites: StateFlow<List<Movie>?> = _favorites

    suspend fun loadFavorites() {
        mutex.withLock {
            val savedString = withContext(Dispatchers.IO) {
                prefs.getString("favorite_ids", "") ?: ""
            }

            val loaded = if (savedString.isEmpty()) {emptyList() } else {
                try {
                    json.decodeFromString<List<Movie>>(savedString)
                }
                catch (e: Exception) {
                    Log.e("getFavorites", "getFavorites: ${e.message}", e)
                    emptyList()
                }
            }

            _favorites.value = loaded
        }
    }

    suspend fun toggleFavorites(movie: Movie) {
        val updatedList = mutex.withLock {
            val current = _favorites.value?.toMutableList() ?: mutableListOf()

            if (current.contains(movie)) {
                current.remove(movie)
            } else {
                current.add(movie)
            }

            _favorites.value = current

            current
        }

        val stringToSave = json.encodeToString(updatedList)
        withContext(Dispatchers.IO) {
            prefs.edit().putString("favorite_ids", stringToSave).apply()
        }
    }
}
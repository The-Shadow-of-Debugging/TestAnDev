package domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MoviesResponse (
    val movies: List<Movie>
)

@Serializable
data class Movie (
    // идентификатор фильма
    val id: Int,
    // заголовок
    val title: String,
    // год
    val year: Int,
    // дата выхода
    @SerialName("release_date")
    val releaseDate: String = "",
    // рейтинг
    val rating: Float,
    // актерский состав
    val cast: List<String> = emptyList(),
    // жанры
    val genres: List<String> = emptyList(),
    // подробное описание фильма
    val extract: String,
    // ссылка на картинку
    val thumbnail: String,
)

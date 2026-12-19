package ru.nkartyshov.db

import androidx.room.Room
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import ru.nkartyshov.domain.Film
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class FilmDatabaseTest {

    @Test
    fun readsFavoritesInDatabasePages() = runBlocking {
        val directory = Files.createTempDirectory("kinopoisk-favorites-pages").toFile()
        val path = directory.resolve("films.db").absolutePath
        try {
            val database = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
            try {
                val repository = FavoritesRepositoryImpl(database.filmDao())
                val films = (1..45).map { index ->
                    Film(index.toString(), "Film ${index.toString().padStart(2, '0')}", emptyList(), emptyList())
                }
                films.forEach { repository.setFavorite(it, true) }
                assertEquals(films.take(20), repository.getFavoritesPage(0, 20))
                assertEquals(films.drop(20).take(20), repository.getFavoritesPage(20, 20))
                assertEquals(films.drop(40), repository.getFavoritesPage(40, 20))
                repository.setFavorite(films[22], false)
                assertEquals(films.filterNot { it.id == films[22].id }.drop(20).take(20),
                    repository.getFavoritesPage(20, 20))
            } finally {
                database.close()
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun observesFavoritesAndPersistsAfterReopen() = runBlocking {
        val directory = Files.createTempDirectory("kinopoisk-db").toFile()
        val path = directory.resolve("films.db").absolutePath
        val first = Film(
            id = "1",
            name = "Film",
            genres = listOf("драма", "a,b", "a\"b", ""),
            countries = listOf("Россия"),
            year = 2020,
            ratingKinopoisk = 7.5,
            posterUrl = "https://example.org/poster",
            description = "Description",
        )
        val second = Film("2", "Film", emptyList(), emptyList())

        try {
            val database = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
            try {
                val repository = FavoritesRepositoryImpl(database.filmDao())
                val updates = Channel<List<Film>>(Channel.UNLIMITED)
                val observer = launch {
                    repository.observeFavorites().collect { updates.send(it) }
                }
                try {
                    suspend fun next(): List<Film> = withTimeout(10_000) { updates.receive() }

                    assertEquals(emptyList(), next())
                    repository.setFavorite(second, true)
                    assertEquals(listOf(second), next())
                    repository.setFavorite(first, true)
                    assertEquals(listOf(first, second), next())
                    repository.setFavorite(first, true)
                    assertEquals(listOf(first, second), withTimeout(10_000) {
                        repository.observeFavorites().first()
                    })
                    repository.setFavorite(second, false)
                    assertEquals(listOf(first), next())
                    repository.setFavorite(Film("3", "Missing", emptyList(), emptyList()), false)
                    assertEquals(listOf(first), withTimeout(10_000) {
                        repository.observeFavorites().first()
                    })
                } finally {
                    observer.cancelAndJoin()
                    updates.close()
                }
            } finally {
                database.close()
            }

            val reopened = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
            try {
                val repository = FavoritesRepositoryImpl(reopened.filmDao())
                assertEquals(listOf(first), withTimeout(10_000) {
                    repository.observeFavorites().first()
                })
                // Removing a favorite must not delete its stored metadata.
                assertEquals(1, reopened.filmDao().setFavorite(second.id, true))
                assertEquals(listOf(first, second), withTimeout(10_000) {
                    repository.observeFavorites().first()
                })
            } finally {
                reopened.close()
            }
        } finally {
            directory.deleteRecursively()
        }
    }
}

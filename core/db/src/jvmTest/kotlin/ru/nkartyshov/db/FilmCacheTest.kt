package ru.nkartyshov.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import ru.nkartyshov.domain.Film
import ru.nkartyshov.domain.FilmPage
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FilmCacheTest {

    @Test
    fun preservesFavoritesAndDetailsAcrossRefreshAndReopen() = runBlocking {
        val directory = Files.createTempDirectory("kinopoisk-catalog").toFile()
        val path = directory.resolve("films.db").absolutePath
        val first = Film("1", "First", emptyList(), emptyList(), description = "Details")
        val second = Film("2", "Second", emptyList(), emptyList())
        val updated = first.copy(name = "Updated", description = null)
        val stored = updated.copy(description = first.description)

        try {
            val database = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
            try {
                val dao = database.filmDao()
                val cache = FilmCacheImpl(dao)
                val favorites = FavoritesRepositoryImpl(dao)
                assertNull(cache.getPage(1))
                cache.savePage(1, FilmPage(listOf(first, second), 2))
                favorites.setFavorite(first, true)
                cache.savePage(1, FilmPage(listOf(second, updated), 3))
                assertEquals(FilmPage(listOf(second, stored), 3), cache.getPage(1))
                assertEquals(listOf(stored), withTimeout(10_000) { favorites.observeFavorites().first() })
                cache.savePage(2, FilmPage(emptyList(), 2))
                assertEquals(FilmPage(emptyList(), 2), cache.getPage(2))
            } finally {
                database.close()
            }

            val reopened = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
            try {
                val dao = reopened.filmDao()
                val cache = FilmCacheImpl(dao)
                val favorites = FavoritesRepositoryImpl(dao)
                assertEquals(FilmPage(listOf(second, stored), 3), cache.getPage(1))
                assertEquals(stored, cache.getFilm(first.id))
                assertEquals(FilmPage(emptyList(), 2), cache.getPage(2))
                assertNull(cache.getPage(3))
                assertEquals(listOf(stored), withTimeout(10_000) { favorites.observeFavorites().first() })
                favorites.setFavorite(first, false)
                assertEquals(emptyList(), withTimeout(10_000) { favorites.observeFavorites().first() })
                assertEquals(FilmPage(listOf(second, stored), 3), cache.getPage(1))
                favorites.setFavorite(first, true)
                assertEquals(listOf(stored), withTimeout(10_000) { favorites.observeFavorites().first() })
            } finally {
                reopened.close()
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun upgradesVersionTwoWithFavorites() = runBlocking {
        val directory = Files.createTempDirectory("kinopoisk-v2").toFile()
        val path = directory.resolve("films.db").absolutePath
        try {
            BundledSQLiteDriver().open(path).use { connection ->
                connection.execSQL(
                    "CREATE TABLE films (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, " +
                        "genres TEXT NOT NULL, countries TEXT NOT NULL, year INTEGER, " +
                        "ratingKinopoisk REAL, posterUrl TEXT, description TEXT, " +
                        "favorite INTEGER NOT NULL DEFAULT 0)",
                )
                connection.execSQL(
                    "INSERT INTO films (id, name, genres, countries, favorite) " +
                        "VALUES ('1', 'Favorite', '[]', '[]', 1)",
                )
                connection.execSQL("PRAGMA user_version = 2")
            }
            val database = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
            try {
                val dao = database.filmDao()
                val favorites = FavoritesRepositoryImpl(dao)
                val cache = FilmCacheImpl(dao)
                val film = Film("1", "Favorite", emptyList(), emptyList())
                assertEquals(listOf(film), withTimeout(10_000) { favorites.observeFavorites().first() })
                assertNull(cache.getPage(1))
                cache.savePage(1, FilmPage(listOf(film), 1))
                assertEquals(FilmPage(listOf(film), 1), cache.getPage(1))
                assertEquals(listOf(film), withTimeout(10_000) { favorites.observeFavorites().first() })
            } finally {
                database.close()
            }
        } finally {
            directory.deleteRecursively()
        }
    }
}

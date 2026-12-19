package ru.nkartyshov.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import ru.nkartyshov.domain.Film
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class FilmMigrationTest {

    @Test
    fun migratesGeneratedVersionTwoAndThreeSchemas() = runBlocking {
        for (version in 2..3) {
            val directory = Files.createTempDirectory("kinopoisk-migration-v$version").toFile()
            val path = directory.resolve("films.db").absolutePath
            try {
                val schema = checkNotNull(javaClass.getResourceAsStream(
                    "/ru.nkartyshov.db.FilmDatabase/$version.json",
                )).bufferedReader().use { Json.parseToJsonElement(it.readText()).jsonObject }
                    .getValue("database").jsonObject

                BundledSQLiteDriver().open(path).use { connection ->
                    schema.getValue("entities").jsonArray.forEach { rawEntity ->
                        val entity = rawEntity.jsonObject
                        val table = entity.getValue("tableName").jsonPrimitive.content
                        connection.execSQL(entity.getValue("createSql").jsonPrimitive.content
                            .replace("${'$'}{TABLE_NAME}", table))
                    }
                    schema.getValue("setupQueries").jsonArray.forEach {
                        connection.execSQL(it.jsonPrimitive.content)
                    }
                    connection.execSQL("INSERT INTO films (id, name, genres, countries, favorite) " +
                        "VALUES ('42', 'Old film', '[]', '[]', 1)")
                    connection.execSQL("PRAGMA user_version = $version")
                }

                val database = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
                try {
                    assertEquals(listOf("42"), withTimeout(10_000) {
                        FavoritesRepositoryImpl(database.filmDao()).observeFavorites().first().map { it.id }
                    })
                } finally {
                    database.close()
                }
                BundledSQLiteDriver().open(path).use { connection ->
                    connection.prepare("PRAGMA user_version").use { statement ->
                        check(statement.step())
                        assertEquals(4L, statement.getLong(0))
                    }
                }
            } finally {
                directory.deleteRecursively()
            }
        }
    }

    @Test
    fun migratesVersionOneWithoutLosingFilms() = runBlocking {
        val directory = Files.createTempDirectory("kinopoisk-migration").toFile()
        val path = directory.resolve("films.db").absolutePath
        val film = Film(
            id = "42",
            name = "Old film",
            genres = listOf("драма", "комедия"),
            countries = listOf("Россия"),
            year = 2000,
            ratingKinopoisk = 8.0,
            posterUrl = "https://example.org/42",
            description = "Old description",
        )

        try {
            val schema = checkNotNull(javaClass.getResourceAsStream("/ru.nkartyshov.db.FilmDatabase/1.json"))
                .bufferedReader().use { Json.parseToJsonElement(it.readText()).jsonObject }
                .getValue("database").jsonObject

            BundledSQLiteDriver().open(path).use { connection ->
                val entity = schema.getValue("entities").jsonArray.single().jsonObject
                val table = entity.getValue("tableName").jsonPrimitive.content
                val createSql = entity.getValue("createSql").jsonPrimitive.content
                connection.execSQL(createSql.replace("${'$'}{TABLE_NAME}", table))
                schema.getValue("setupQueries").jsonArray.forEach {
                    connection.execSQL(it.jsonPrimitive.content)
                }
                connection.execSQL("PRAGMA user_version = 1")
                val converters = FilmConverters()
                connection.prepare(
                    "INSERT INTO films (id, name, genres, countries, year, ratingKinopoisk, posterUrl, description) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                ).use { statement ->
                    statement.bindText(1, film.id)
                    statement.bindText(2, film.name)
                    statement.bindText(3, converters.encode(film.genres))
                    statement.bindText(4, converters.encode(film.countries))
                    statement.bindLong(5, checkNotNull(film.year).toLong())
                    statement.bindDouble(6, checkNotNull(film.ratingKinopoisk))
                    statement.bindText(7, checkNotNull(film.posterUrl))
                    statement.bindText(8, checkNotNull(film.description))
                    statement.step()
                }
            }

            val database = Room.databaseBuilder<FilmDatabase>(name = path).buildFilmDatabase()
            try {
                val dao = database.filmDao()
                val repository = FavoritesRepositoryImpl(dao)
                assertEquals(emptyList(), withTimeout(10_000) {
                    repository.observeFavorites().first()
                })
                assertEquals(1, dao.setFavorite(film.id, true))
                assertEquals(listOf(film), withTimeout(10_000) {
                    repository.observeFavorites().first()
                })
            } finally {
                database.close()
            }

            BundledSQLiteDriver().open(path).use { connection ->
                connection.prepare("PRAGMA user_version").use { statement ->
                    check(statement.step())
                    assertEquals(4L, statement.getLong(0))
                }
            }
        } finally {
            directory.deleteRecursively()
        }
    }
}

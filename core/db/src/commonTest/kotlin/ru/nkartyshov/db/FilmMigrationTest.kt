package ru.nkartyshov.db

import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FilmMigrationSqlTest {

    @Test
    fun addsCatalogPagesWithoutLosingFavorites() {
        BundledSQLiteDriver().open(":memory:").use { connection ->
            connection.execSQL(
                "CREATE TABLE films (id TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, " +
                    "genres TEXT NOT NULL, countries TEXT NOT NULL, year INTEGER, " +
                    "ratingKinopoisk REAL, posterUrl TEXT, description TEXT, " +
                    "favorite INTEGER NOT NULL DEFAULT 0)",
            )
            connection.execSQL(
                "INSERT INTO films (id, name, genres, countries, description, favorite) " +
                    "VALUES ('1', 'Favorite', '[]', '[]', 'Details', 1), " +
                    "('2', 'Other', '[]', '[]', NULL, 0)",
            )

            FilmMigration2To3.migrate(connection)

            connection.prepare("SELECT id, name, description, favorite FROM films ORDER BY id").use {
                assertTrue(it.step())
                assertEquals("1", it.getText(0))
                assertEquals("Favorite", it.getText(1))
                assertEquals("Details", it.getText(2))
                assertEquals(1L, it.getLong(3))
                assertTrue(it.step())
                assertEquals("2", it.getText(0))
                assertEquals(0L, it.getLong(3))
                assertEquals(false, it.step())
            }
            connection.execSQL("INSERT INTO catalog_pages (page, filmIds) VALUES (1, '[\"2\",\"1\"]')")
            FilmMigration3To4.migrate(connection)
            connection.prepare("SELECT filmIds, totalPages FROM catalog_pages WHERE page = 1").use {
                assertTrue(it.step())
                assertEquals("[\"2\",\"1\"]", it.getText(0))
                assertTrue(it.isNull(1))
            }
            connection.prepare("SELECT description, favorite FROM films WHERE id = '1'").use {
                assertTrue(it.step())
                assertEquals("Details", it.getText(0))
                assertEquals(1L, it.getLong(1))
            }
        }
    }
}

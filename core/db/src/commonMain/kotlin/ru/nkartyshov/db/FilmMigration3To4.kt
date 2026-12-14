package ru.nkartyshov.db

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal object FilmMigration3To4 : Migration(3, 4) {

    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE catalog_pages ADD COLUMN totalPages INTEGER")
    }
}

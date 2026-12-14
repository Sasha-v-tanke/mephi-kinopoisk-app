package ru.nkartyshov.db

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

internal object FilmMigration2To3 : Migration(2, 3) {

    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS catalog_pages (page INTEGER NOT NULL, filmIds TEXT NOT NULL, PRIMARY KEY(page))",
        )
    }
}

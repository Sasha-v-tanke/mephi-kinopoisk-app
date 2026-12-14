package ru.nkartyshov.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.room.TypeConverters
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

@Database(entities = [FilmEntity::class], version = 1, exportSchema = true)
@TypeConverters(FilmConverters::class)
@ConstructedBy(FilmDatabaseConstructor::class)
internal abstract class FilmDatabase : RoomDatabase() {

    abstract fun filmDao(): FilmDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
internal expect object FilmDatabaseConstructor : RoomDatabaseConstructor<FilmDatabase> {
    override fun initialize(): FilmDatabase
}

internal fun RoomDatabase.Builder<FilmDatabase>.buildFilmDatabase(): FilmDatabase =
    setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

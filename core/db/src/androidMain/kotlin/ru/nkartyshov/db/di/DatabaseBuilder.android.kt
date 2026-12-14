package ru.nkartyshov.db.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.scope.Scope
import ru.nkartyshov.db.FilmDatabase

internal actual fun Scope.createDatabaseBuilder(): RoomDatabase.Builder<FilmDatabase> {
    val context = get<Context>().applicationContext
    val file = context.getDatabasePath(DATABASE_NAME)
    val directory = checkNotNull(file.parentFile)
    check(directory.isDirectory || directory.mkdirs() || directory.isDirectory)
    return Room.databaseBuilder<FilmDatabase>(context, name = file.absolutePath)
}

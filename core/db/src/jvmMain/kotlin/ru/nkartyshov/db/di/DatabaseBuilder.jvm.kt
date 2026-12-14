package ru.nkartyshov.db.di

import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.scope.Scope
import ru.nkartyshov.db.FilmDatabase
import java.io.File

internal actual fun Scope.createDatabaseBuilder(): RoomDatabase.Builder<FilmDatabase> {
    val defaultFile = File(File(System.getProperty("user.home"), ".kinopoiskapp"), DATABASE_NAME)
    val file = File(getProperty(FILM_DATABASE_PATH_PROPERTY, defaultFile.absolutePath)).absoluteFile
    val directory = checkNotNull(file.parentFile)
    check(directory.isDirectory || directory.mkdirs() || directory.isDirectory)
    return Room.databaseBuilder<FilmDatabase>(name = file.absolutePath)
}

package ru.nkartyshov.db.di

import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import ru.nkartyshov.db.FilmDatabase
import java.io.File

internal actual val platformDatabaseModule: Module = module {
    single<RoomDatabase.Builder<FilmDatabase>> {
        val defaultFile = File(File(System.getProperty("user.home"), ".kinopoiskapp"), DATABASE_NAME)
        val file = File(getProperty(FILM_DATABASE_PATH_PROPERTY, defaultFile.absolutePath)).absoluteFile
        val directory = checkNotNull(file.parentFile)
        check(directory.isDirectory || directory.mkdirs() || directory.isDirectory)
        Room.databaseBuilder<FilmDatabase>(name = file.absolutePath)
    }
}

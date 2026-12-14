package ru.nkartyshov.db.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import org.koin.core.module.Module
import org.koin.dsl.module
import ru.nkartyshov.db.FilmDatabase

internal actual val platformDatabaseModule: Module = module {
    single<RoomDatabase.Builder<FilmDatabase>> {
        val context = get<Context>().applicationContext
        val file = context.getDatabasePath(DATABASE_NAME)
        val directory = checkNotNull(file.parentFile)
        check(directory.isDirectory || directory.mkdirs() || directory.isDirectory)
        Room.databaseBuilder<FilmDatabase>(context, name = file.absolutePath)
    }
}

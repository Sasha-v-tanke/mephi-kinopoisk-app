package ru.nkartyshov.db.di

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask
import ru.nkartyshov.db.FilmDatabase

@OptIn(ExperimentalForeignApi::class)
internal actual val platformDatabaseModule: Module = module {
    single<RoomDatabase.Builder<FilmDatabase>> {
        val directory = checkNotNull(
            NSFileManager.defaultManager.URLForDirectory(
                directory = NSApplicationSupportDirectory,
                inDomain = NSUserDomainMask,
                appropriateForURL = null,
                create = true,
                error = null,
            )?.path,
        )
        Room.databaseBuilder<FilmDatabase>(name = "$directory/$DATABASE_NAME")
    }
}

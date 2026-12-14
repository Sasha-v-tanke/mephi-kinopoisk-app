package ru.nkartyshov.db.di

import androidx.room.RoomDatabase
import org.koin.core.scope.Scope
import ru.nkartyshov.db.FilmDatabase

internal expect fun Scope.createDatabaseBuilder(): RoomDatabase.Builder<FilmDatabase>

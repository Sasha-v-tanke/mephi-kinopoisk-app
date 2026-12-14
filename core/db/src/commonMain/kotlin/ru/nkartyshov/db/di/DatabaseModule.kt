package ru.nkartyshov.db.di

import androidx.room.RoomDatabase
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ru.nkartyshov.db.FavoritesRepositoryImpl
import ru.nkartyshov.db.FilmDao
import ru.nkartyshov.db.FilmDatabase
import ru.nkartyshov.db.buildFilmDatabase
import ru.nkartyshov.domain.FavoritesRepository

internal const val DATABASE_NAME = "kinopoisk.db"
const val FILM_DATABASE_PATH_PROPERTY = "filmDatabasePath"

val databaseModule = module {
    includes(platformDatabaseModule)

    single {
        get<RoomDatabase.Builder<FilmDatabase>>().buildFilmDatabase()
    } onClose {
        it?.close()
    }

    single<FilmDao> { get<FilmDatabase>().filmDao() }
    singleOf(::FavoritesRepositoryImpl).bind<FavoritesRepository>()
}

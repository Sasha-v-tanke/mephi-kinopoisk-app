package ru.nkartyshov.domain.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ru.nkartyshov.domain.CachedFilmRepository
import ru.nkartyshov.domain.FilmRepository
import ru.nkartyshov.domain.use_case.GetFavoritesUseCase
import ru.nkartyshov.domain.use_case.GetFavoritesUseCaseImpl
import ru.nkartyshov.domain.use_case.GetFavoritesPageUseCase
import ru.nkartyshov.domain.use_case.GetFavoritesPageUseCaseImpl
import ru.nkartyshov.domain.use_case.GetFilmUseCase
import ru.nkartyshov.domain.use_case.GetFilmUseCaseImpl
import ru.nkartyshov.domain.use_case.GetFilmsUseCase
import ru.nkartyshov.domain.use_case.GetFilmsUseCaseIml
import ru.nkartyshov.domain.use_case.SetFavoriteUseCase
import ru.nkartyshov.domain.use_case.SetFavoriteUseCaseImpl

val domainModule = module {
    singleOf(::CachedFilmRepository).bind<FilmRepository>()
    factoryOf(::SetFavoriteUseCaseImpl).bind<SetFavoriteUseCase>()
    factoryOf(::GetFavoritesUseCaseImpl).bind<GetFavoritesUseCase>()
    factoryOf(::GetFavoritesPageUseCaseImpl).bind<GetFavoritesPageUseCase>()
    factoryOf(::GetFilmUseCaseImpl).bind<GetFilmUseCase>()
    factoryOf(::GetFilmsUseCaseIml).bind<GetFilmsUseCase>()
}

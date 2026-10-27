package ru.nkartyshov.domain.di

import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ru.nkartyshov.domain.FilmRepository
import ru.nkartyshov.domain.FilmRepositoryImpl
import ru.nkartyshov.domain.use_case.GetFilmUseCase
import ru.nkartyshov.domain.use_case.GetFilmUseCaseImpl
import ru.nkartyshov.domain.use_case.GetFilmsUseCase
import ru.nkartyshov.domain.use_case.GetFilmsUseCaseIml

val domainModule = module {
    singleOf(::FilmRepositoryImpl).bind<FilmRepository>()

    factoryOf(::GetFilmUseCaseImpl).bind<GetFilmUseCase>()
    factoryOf(::GetFilmsUseCaseIml).bind<GetFilmsUseCase>()
}
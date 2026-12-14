package ru.nkartyshov.domain.di

import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ru.nkartyshov.domain.use_case.GetFilmUseCase
import ru.nkartyshov.domain.use_case.GetFilmUseCaseImpl
import ru.nkartyshov.domain.use_case.GetFilmsUseCase
import ru.nkartyshov.domain.use_case.GetFilmsUseCaseIml

val domainModule = module {
    factoryOf(::GetFilmUseCaseImpl).bind<GetFilmUseCase>()
    factoryOf(::GetFilmsUseCaseIml).bind<GetFilmsUseCase>()
}

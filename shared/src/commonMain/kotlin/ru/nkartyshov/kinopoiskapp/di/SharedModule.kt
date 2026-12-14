package ru.nkartyshov.kinopoiskapp.di

import org.koin.dsl.module
import ru.nkartyshov.db.di.databaseModule
import ru.nkartyshov.detail.di.detailModule
import ru.nkartyshov.domain.di.domainModule
import ru.nkartyshov.favorites.di.favoritesModule
import ru.nkartyshov.main.di.mainModule
import ru.nkartyshov.network.di.networkModule

val sharedModule = module {
    includes(networkModule, databaseModule, domainModule, mainModule, detailModule, favoritesModule)
}

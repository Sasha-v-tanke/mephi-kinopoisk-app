package ru.nkartyshov.favorites.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.nkartyshov.favorites.FavoritesViewModel

val favoritesModule = module {
    viewModelOf(::FavoritesViewModel)
}

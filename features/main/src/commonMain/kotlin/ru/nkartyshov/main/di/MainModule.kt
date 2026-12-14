package ru.nkartyshov.main.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.nkartyshov.main.MainViewModel

val mainModule = module {
    viewModelOf(::MainViewModel)
}
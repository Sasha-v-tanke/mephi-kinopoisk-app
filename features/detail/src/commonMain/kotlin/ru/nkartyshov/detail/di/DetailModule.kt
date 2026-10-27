package ru.nkartyshov.detail.di

import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ru.nkartyshov.detail.DetailVewModel

val detailModule = module {
    viewModelOf(::DetailVewModel)
}
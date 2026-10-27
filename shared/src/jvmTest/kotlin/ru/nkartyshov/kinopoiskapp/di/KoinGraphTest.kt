package ru.nkartyshov.kinopoiskapp.di

import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verifyAll
import kotlin.test.Test

class KoinGraphTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun verify() {
        listOf(sharedModule)
            .verifyAll()
    }
}
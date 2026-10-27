package ru.nkartyshov.kinopoiskapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import org.koin.compose.KoinApplication
import org.koin.dsl.koinConfiguration
import ru.nkartyshov.kinopoiskapp.di.sharedModule
import ru.nkartyshov.main.MainScreen

@Composable
@Preview
fun App() {
    MaterialTheme {
        KoinApplication(configuration = koinConfiguration { modules(sharedModule) }) {
            MainScreen()
        }
    }
}
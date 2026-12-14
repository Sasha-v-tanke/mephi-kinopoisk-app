package ru.nkartyshov.kinopoiskapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "KinopoiskApp",
    ) {
        App(apiKey = System.getenv("KINOPOISK_API_KEY").orEmpty())
    }
}

package ru.nkartyshov.kinopoiskapp

import androidx.compose.ui.window.ComposeUIViewController

fun MainViewController(apiKey: String) = ComposeUIViewController { App(apiKey) }

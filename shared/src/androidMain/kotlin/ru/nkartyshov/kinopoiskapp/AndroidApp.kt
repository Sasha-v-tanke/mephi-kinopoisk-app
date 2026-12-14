package ru.nkartyshov.kinopoiskapp

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import org.koin.dsl.module

@Composable
fun AndroidApp(apiKey: String = "") {
    val context = LocalContext.current.applicationContext
    val platformModule = remember(context) {
        module {
            single<Context> { context }
        }
    }
    App(apiKey, platformModule)
}

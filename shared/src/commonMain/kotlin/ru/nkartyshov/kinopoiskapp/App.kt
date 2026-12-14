package ru.nkartyshov.kinopoiskapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.dsl.koinConfiguration
import ru.nkartyshov.detail.DetailScreen
import ru.nkartyshov.favorites.FavoritesScreen
import ru.nkartyshov.kinopoiskapp.di.sharedModule
import ru.nkartyshov.main.MainScreen
import ru.nkartyshov.main.MainViewModel
import ru.nkartyshov.network.di.KINOPOISK_API_KEY_PROPERTY

@Composable
fun App(apiKey: String = "") {
    App(apiKey, platformModule = null)
}

@Composable
internal fun App(apiKey: String, platformModule: Module?) {
    MaterialTheme {
        KoinApplication(
            configuration = koinConfiguration {
                properties(mapOf(KINOPOISK_API_KEY_PROPERTY to apiKey))
                modules(*listOfNotNull(sharedModule, platformModule).toTypedArray())
            },
        ) {
            val mainViewModel: MainViewModel = koinViewModel()
            var selectedFilmId by rememberSaveable { mutableStateOf<String?>(null) }
            var favoritesOpened by rememberSaveable { mutableStateOf(false) }

            val id = selectedFilmId
            if (favoritesOpened) {
                FavoritesScreen(onBack = { favoritesOpened = false })
            } else if (id == null) {
                MainScreen(
                    onOpenFilm = { selectedFilmId = it },
                    onOpenFavorites = { favoritesOpened = true },
                    viewModel = mainViewModel,
                )
            } else {
                val owner = remember(id) {
                    object : ViewModelStoreOwner {
                        override val viewModelStore = ViewModelStore()
                    }
                }

                DisposableEffect(owner) {
                    onDispose { owner.viewModelStore.clear() }
                }

                CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                    DetailScreen(id = id, onBack = { selectedFilmId = null })
                }
            }
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}

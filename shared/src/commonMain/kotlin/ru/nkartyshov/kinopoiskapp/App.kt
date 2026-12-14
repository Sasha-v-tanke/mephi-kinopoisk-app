package ru.nkartyshov.kinopoiskapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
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
import ru.nkartyshov.profile.ProfileScreen

private val appRouteSaver = Saver<AppRoute, String>(
    save = { it.toSavedRoute() },
    restore = ::restoreAppRoute,
)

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
            var route by rememberSaveable(stateSaver = appRouteSaver) { mutableStateOf<AppRoute>(AppRoute.Main) }

            when (val current = route) {
                AppRoute.Main -> MainScreen(
                    onOpenFilm = { route = AppRoute.Detail(it) },
                    onOpenFavorites = { route = AppRoute.Favorites },
                    onOpenProfile = { route = AppRoute.Profile },
                    viewModel = mainViewModel,
                )
                AppRoute.Favorites -> FavoritesScreen(onBack = { route = AppRoute.Main })
                AppRoute.Profile -> ProfileScreen(onBack = { route = AppRoute.Main })
                is AppRoute.Detail -> {
                    val owner = remember(current.id) {
                        object : ViewModelStoreOwner {
                            override val viewModelStore = ViewModelStore()
                        }
                    }

                    DisposableEffect(owner) {
                        onDispose { owner.viewModelStore.clear() }
                    }

                    CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                        DetailScreen(id = current.id, onBack = { route = AppRoute.Main })
                    }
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

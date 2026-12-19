package ru.nkartyshov.kinopoiskapp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass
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

private val navigationConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(AppRoute.Main::class, AppRoute.Main.serializer())
            subclass(AppRoute.Detail::class, AppRoute.Detail.serializer())
            subclass(AppRoute.Favorites::class, AppRoute.Favorites.serializer())
            subclass(AppRoute.Profile::class, AppRoute.Profile.serializer())
        }
    }
}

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
            val backStack = rememberNavBackStack(navigationConfig, AppRoute.Main)
            val goBack = { if (backStack.size > 1) backStack.removeLast() }

            NavDisplay(
                backStack = backStack,
                onBack = goBack,
                entryProvider = entryProvider {
                    entry<AppRoute.Main> {
                        MainScreen(
                            onOpenFilm = { backStack.add(AppRoute.Detail(it)) },
                            onOpenFavorites = { backStack.add(AppRoute.Favorites) },
                            onOpenProfile = { backStack.add(AppRoute.Profile) },
                            viewModel = mainViewModel,
                        )
                    }
                    entry<AppRoute.Favorites> {
                        FavoritesScreen(
                            onOpenFilm = { backStack.add(AppRoute.Detail(it)) },
                            onBack = goBack,
                        )
                    }
                    entry<AppRoute.Profile> {
                        ProfileScreen(onBack = goBack)
                    }
                    entry<AppRoute.Detail> { current ->
                        val owner = remember(current.id) {
                            object : ViewModelStoreOwner {
                                override val viewModelStore = ViewModelStore()
                            }
                        }
                        DisposableEffect(owner) {
                            onDispose { owner.viewModelStore.clear() }
                        }
                        CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                            DetailScreen(id = current.id, onBack = goBack)
                        }
                    }
                },
            )
        }
    }
}

@Preview
@Composable
private fun AppPreview() {
    App()
}

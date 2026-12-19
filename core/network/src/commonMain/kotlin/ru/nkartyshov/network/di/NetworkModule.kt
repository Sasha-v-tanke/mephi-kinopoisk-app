package ru.nkartyshov.network.di

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.withOptions
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ru.nkartyshov.domain.FilmRemoteDataSource
import ru.nkartyshov.domain.FilmRequestException
import ru.nkartyshov.domain.FilmRequestFailure
import ru.nkartyshov.network.FilmRepositoryImpl
import ru.nkartyshov.network.KinopoiskApi
import ru.nkartyshov.network.KinopoiskApiImpl

const val KINOPOISK_API_KEY_PROPERTY = "kinopoiskApiKey"

val networkModule = module {
    single {
        val apiKey = getProperty(KINOPOISK_API_KEY_PROPERTY, "")
        HttpClient {
            configureKinopoisk(apiKey)
        }
    } withOptions {
        onClose { it?.close() }
    }

    singleOf(::KinopoiskApiImpl).bind<KinopoiskApi>()
    singleOf(::FilmRepositoryImpl).bind<FilmRemoteDataSource>()
}

internal fun HttpClientConfig<*>.configureKinopoisk(apiKey: String) {
    install(ContentNegotiation) {
        json(Json {
            ignoreUnknownKeys = true
        })
    }

    install(HttpTimeout) {
        requestTimeoutMillis = 15_000
    }

    followRedirects = false
    expectSuccess = true
    defaultRequest {
        if (apiKey.isBlank()) {
            throw FilmRequestException("Не настроен ключ Kinopoisk API", failure = FilmRequestFailure.MISSING_API_KEY)
        }

        url("https://kinopoiskapiunofficial.tech/api/v2.2/")
        header("X-API-KEY", apiKey)
    }
}

package ru.nkartyshov.network.di

import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.DEFAULT
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import ru.nkartyshov.domain.FilmRepository
import ru.nkartyshov.network.FilmRepositoryImpl
import ru.nkartyshov.network.KinopoiskApi
import ru.nkartyshov.network.KinopoiskApiImpl

val networkModule = module {
    single {
        HttpClient {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    ignoreUnknownKeys = true
                })
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = LogLevel.BODY
            }

            expectSuccess = true
            defaultRequest {
                url("https://kinopoiskapiunofficial.tech/api/v2.2/")
                header("X-API-KEY", "7dd33f8b-8de5-440f-a5f0-4ac1dcfbad27")
            }
        }
    }

    singleOf(::KinopoiskApiImpl).bind<KinopoiskApi>()
    singleOf(::FilmRepositoryImpl).bind<FilmRepository>()
}
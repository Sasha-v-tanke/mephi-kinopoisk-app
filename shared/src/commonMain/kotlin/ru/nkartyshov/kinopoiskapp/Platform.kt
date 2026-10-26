package ru.nkartyshov.kinopoiskapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
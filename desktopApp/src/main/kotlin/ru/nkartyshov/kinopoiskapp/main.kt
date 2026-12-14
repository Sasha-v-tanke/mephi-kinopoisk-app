package ru.nkartyshov.kinopoiskapp

import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.jetbrains.compose.resources.decodeToImageBitmap

private object AppIconResource

fun main() = application {
    val icon = remember {
        val bytes = requireNotNull(AppIconResource::class.java.getResourceAsStream("/icons/app.png"))
            .use { it.readBytes() }
        BitmapPainter(bytes.decodeToImageBitmap())
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "KinopoiskApp",
        icon = icon,
    ) {
        App(apiKey = System.getenv("KINOPOISK_API_KEY").orEmpty())
    }
}

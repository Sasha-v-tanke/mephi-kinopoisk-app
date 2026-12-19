package ru.nkartyshov.favorites

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import coil3.compose.AsyncImage
import ru.nkartyshov.domain.Film

@Composable
internal fun FavoriteFilmCard(film: Film, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f),
            model = film.posterUrl,
            contentDescription = film.name,
        )
        Text(film.name)
    }
}

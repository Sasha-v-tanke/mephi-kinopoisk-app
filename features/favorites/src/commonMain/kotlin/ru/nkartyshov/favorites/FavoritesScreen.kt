package ru.nkartyshov.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

@Composable
fun FavoritesScreen() {
    Column {
        TopAppBar(title = { Text(text = "Favorites") })

        Text(text = "Favorites screen")
    }
}

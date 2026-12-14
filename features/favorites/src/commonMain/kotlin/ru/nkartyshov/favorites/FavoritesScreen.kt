package ru.nkartyshov.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

@Composable
fun FavoritesScreen(
    onBack: () -> Unit = {},
) {
    Column {
        TopAppBar(
            title = { Text(text = "Favorites") },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text(text = "Назад")
                }
            },
        )

        Text(text = "Favorites screen")
    }
}

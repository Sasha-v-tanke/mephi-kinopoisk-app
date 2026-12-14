package ru.nkartyshov.favorites

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import ru.nkartyshov.favorites.resources.Res
import ru.nkartyshov.favorites.resources.back
import ru.nkartyshov.favorites.resources.favorites
import ru.nkartyshov.favorites.resources.favorites_screen

@Composable
fun FavoritesScreen(
    onBack: () -> Unit = {},
) {
    Column {
        TopAppBar(
            title = { Text(text = stringResource(Res.string.favorites)) },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text(text = stringResource(Res.string.back))
                }
            },
        )

        Text(text = stringResource(Res.string.favorites_screen))
    }
}

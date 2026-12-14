package ru.nkartyshov.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.stringResource
import ru.nkartyshov.profile.resources.Res
import ru.nkartyshov.profile.resources.back
import ru.nkartyshov.profile.resources.profile
import ru.nkartyshov.profile.resources.profile_screen

@Composable
fun ProfileScreen(
    onBack: () -> Unit = {},
) {
    Column {
        TopAppBar(
            title = { Text(text = stringResource(Res.string.profile)) },
            navigationIcon = {
                TextButton(onClick = onBack) {
                    Text(text = stringResource(Res.string.back))
                }
            },
        )

        Text(text = stringResource(Res.string.profile_screen))
    }
}

package ru.nkartyshov.main

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun MainScreen() {
    Column {
        TopAppBar(
            title = { Text(text = getPlatformName()) }
        )

        Text(text = "Main screen")
    }
}

@Composable
@Preview
private fun MainScreenPreview() {
    MaterialTheme {
        MainScreen()
    }
}

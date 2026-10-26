package ru.nkartyshov.main

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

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
private fun MainScreenPreview() {
    MaterialTheme {
        MainScreen()
    }
}

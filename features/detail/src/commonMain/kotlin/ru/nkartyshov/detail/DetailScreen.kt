package ru.nkartyshov.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable

@Composable
fun DetailScreen(id: String) {
    Column {
        TopAppBar(title = { Text(text = "Film $id") })

        Text(text = "Detail screen")
    }
}
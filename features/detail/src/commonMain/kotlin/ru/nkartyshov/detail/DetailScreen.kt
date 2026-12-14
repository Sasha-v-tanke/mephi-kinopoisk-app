package ru.nkartyshov.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun DetailScreen(
    id: String,
    viewModel: DetailVewModel = koinViewModel { parametersOf(id) }
) {
    Column {
        TopAppBar(title = { Text(text = "Film $id") })

        Text(text = "Detail screen")
    }
}
package ru.nkartyshov.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.koin.compose.viewmodel.koinViewModel
import ru.nkartyshov.domain.Film

@Composable
fun MainScreen(viewModel: MainViewModel = koinViewModel()) {
    MainContent(emptyList())
}

@Composable
private fun MainContent(films: List<Film>) {
    Column {
        TopAppBar(
            title = { Text(text = "Kinopoisk " + getPlatformName()) }
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(films) { film ->
                Column(
                    modifier = Modifier.clickable(onClick = {  }),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .aspectRatio(2f / 3f)
                            .background(Color.Gray)
                    )

                    Text(text = film.name)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    MaterialTheme {
        MainContent(
            listOf(
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
                Film("", "Test", emptyList(), emptyList()),
            )
        )
    }
}

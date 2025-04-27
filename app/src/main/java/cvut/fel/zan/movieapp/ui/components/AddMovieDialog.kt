package cvut.fel.zan.movieapp.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import cvut.fel.zan.movieapp.data.local.Movie

@Composable
fun AddMovieDialog(
    onDismissRequest: () -> Unit,
    onMovieAdded: (Movie) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var releaseYear by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text("Add New Movie") },
        text = {
            Column {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") }
                )
                TextField(
                    value = director,
                    onValueChange = { director = it },
                    label = { Text("Director") }
                )
                TextField(
                    value = releaseYear,
                    onValueChange = { releaseYear = it },
                    label = { Text("Release Year") }
                )
                TextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Genre") }
                )
                TextField(
                    value = rating,
                    onValueChange = { rating = it },
                    label = { Text("Rating (0.0 - 10.0)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (title.isNotBlank() && director.isNotBlank() && releaseYear.isNotBlank() && genre.isNotBlank() && rating.isNotBlank()) {
                    val movie = Movie(
                        id = 0,
                        title = title,
                        director = director,
                        releaseYear = releaseYear.toIntOrNull() ?: 0,
                        genre = genre,
                        rating = rating.toFloatOrNull() ?: 0f,
                        posterUrl = ""
                    )
                    onMovieAdded(movie)
                }
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Cancel")
            }
        }
    )
}

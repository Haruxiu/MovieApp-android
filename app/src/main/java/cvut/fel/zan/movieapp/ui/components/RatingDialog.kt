package cvut.fel.zan.movieapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun RatingDialog(
    currentRating: Double,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedRating by remember { mutableStateOf(currentRating) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedRating) }) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Rate this movie") },
        text = {
            StarRatingBar(
                rating = selectedRating,
                onRatingChanged = { selectedRating = it }
            )
        }
    )
}



@Composable
fun StarRatingBar(
    rating: Double,
    modifier: Modifier = Modifier,
    onRatingChanged: (Double) -> Unit
) {
    Column(modifier = modifier) {
        for (row in 0 until 2) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                for (i in (row * 5 + 1)..(row * 5 + 5)) {
                    val isSelected = i <= rating
                    Icon(
                        imageVector = if (isSelected) Icons.Filled.Star else Icons.Outlined.Star,
                        contentDescription = "Star $i",
                        tint = if (isSelected) Color.Yellow else Color.Gray,
                        modifier = Modifier
                            .size(32.dp)
                            .clickable { onRatingChanged(i.toDouble()) }
                    )
                }
            }
        }
    }
}




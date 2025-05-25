package cvut.fel.zan.movieapp.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cvut.fel.zan.movieapp.ui.viewmodels.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterMenu(
    currentSortOrder: SortOrder?,
    onSortOrderSelected: (SortOrder) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = when (currentSortOrder) {
                    SortOrder.RATING_HIGH_TO_LOW -> "Rating: High to Low"
                    SortOrder.RATING_LOW_TO_HIGH -> "Rating: Low to High"
                    SortOrder.DATE_NEWEST_TO_OLDEST -> "Date: Newest First"
                    SortOrder.DATE_OLDEST_TO_NEWEST -> "Date: Oldest First"
                    SortOrder.TITLE_A_TO_Z -> "Title: A to Z"
                    SortOrder.TITLE_Z_TO_A -> "Title: Z to A"
                    null -> "Sort by"
                }
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Sort options"
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Rating: High to Low") },
                onClick = {
                    onSortOrderSelected(SortOrder.RATING_HIGH_TO_LOW)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Rating: Low to High") },
                onClick = {
                    onSortOrderSelected(SortOrder.RATING_LOW_TO_HIGH)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Date: Newest First") },
                onClick = {
                    onSortOrderSelected(SortOrder.DATE_NEWEST_TO_OLDEST)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Date: Oldest First") },
                onClick = {
                    onSortOrderSelected(SortOrder.DATE_OLDEST_TO_NEWEST)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Title: A to Z") },
                onClick = {
                    onSortOrderSelected(SortOrder.TITLE_A_TO_Z)
                    expanded = false
                }
            )
            DropdownMenuItem(
                text = { Text("Title: Z to A") },
                onClick = {
                    onSortOrderSelected(SortOrder.TITLE_Z_TO_A)
                    expanded = false
                }
            )
        }
    }
} 
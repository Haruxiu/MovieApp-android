package cvut.fel.zan.movieapp.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

@Composable
fun ShowExitDialog(onDismiss: () -> Unit) {

    AlertDialog(
        onDismissRequest = { onDismiss() },
        title = { Text(text = "Exit App?") },
        text = { Text(text = "Are you sure you want to exit the app?") },
        confirmButton = {
            TextButton(onClick = {

                android.os.Process.killProcess(android.os.Process.myPid())
            }) {
                Text(text = "Yes")
            }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) {
                Text(text = "No")
            }
        }
    )

}
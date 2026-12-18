package app.kupe.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import app.kupe.R
import app.kupe.ui.theme.ErrorRed
import app.kupe.ui.theme.Ink

@Composable
fun KupeConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    dismissText: String = stringResource(R.string.action_cancel),
    isDestructive: Boolean = false,
    isLoading: Boolean = false,
) {
    val confirmColor = if (isDestructive) ErrorRed else MaterialTheme.colorScheme.onSurface

    AlertDialog(
        modifier = modifier,
        onDismissRequest = { if (!isLoading) onDismiss() },
        properties = DialogProperties(
            dismissOnBackPress = !isLoading,
            dismissOnClickOutside = !isLoading,
        ),
        containerColor = MaterialTheme.colorScheme.background,
        title = { Text(text = title, fontWeight = FontWeight.Bold) },
        text = { Text(text = message) },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isLoading) {
                Text(text = dismissText, color = if (isLoading) Ink.copy(alpha = 0.4f) else Ink)
            }
        },
        confirmButton = {
            TextButton(onClick = { if (!isLoading) onConfirm() }, enabled = !isLoading) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = confirmText,
                        color = confirmColor,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.alpha(if (isLoading) 0f else 1f),
                    )
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = confirmColor,
                            strokeWidth = 2.dp,
                        )
                    }
                }
            }
        },
    )
}

package app.kupe.ui.profile.edit.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.ui.theme.Coral

@Composable
fun EditProfileLoadFallback(loading: Boolean, onRetry: () -> Unit) {
    if (loading) CircularProgressIndicator(Modifier.padding(8.dp), color = Coral)
    else TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry), color = Coral) }
}
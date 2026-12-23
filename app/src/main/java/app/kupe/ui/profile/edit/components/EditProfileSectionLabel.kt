package app.kupe.ui.profile.edit.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import app.kupe.ui.theme.Coral

@Composable
fun EditProfileSectionLabel(text: String) =
    Text(text, style = MaterialTheme.typography.labelMedium, color = Coral)
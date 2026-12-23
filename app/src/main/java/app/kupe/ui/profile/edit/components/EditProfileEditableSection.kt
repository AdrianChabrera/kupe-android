package app.kupe.ui.profile.edit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.ui.components.KupeButton
import app.kupe.ui.theme.Blush

@Composable
fun EditProfileEditableSection(
    title: String,
    summary: @Composable () -> Unit,
    fullHeight: Boolean = false,
    editor: @Composable ColumnScope.() -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            EditProfileSectionLabel(title)
            IconButton(onClick = { expanded = true }) {
                Icon(Icons.Outlined.Edit, contentDescription = title)
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Blush.copy(alpha = 0.5f)).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            summary()
        }
    }
    if (expanded) {
        EditProfileSheet(
            title = title,
            onDismiss = { expanded = false },
            modifier = if (fullHeight) Modifier.fillMaxHeight(0.92f) else Modifier,
        ) {
            editor()
            KupeButton(
                text = stringResource(R.string.edit_profile_done),
                onClick = { expanded = false },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
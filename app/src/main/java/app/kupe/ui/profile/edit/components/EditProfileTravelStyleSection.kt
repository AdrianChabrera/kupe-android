package app.kupe.ui.profile.edit.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.ui.auth.register.travel_style_step.TravelStyleUi
import app.kupe.ui.auth.register.travel_style_step.TravelStyleViewModel
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.Coral
import coil3.compose.AsyncImage

@Composable
fun EditProfileTravelStyleSection(selectedCode: String?, viewModel: TravelStyleViewModel, onSelect: (String) -> Unit) {
    val styles by viewModel.state.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selected = selectedCode?.let(TravelStyleUi::fromCode)
    Column {
        EditProfileSectionLabel(stringResource(R.string.profile_travel_style))
        StyleRow(selected, Modifier.border(1.dp, Coral, RoundedCornerShape(10.dp)).clickable { expanded = true }) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Coral)
        }
    }
    if (expanded) {
        EditProfileSheet(stringResource(R.string.profile_travel_style), onDismiss = { expanded = false }) {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (styles.loading || styles.error) EditProfileLoadFallback(styles.loading, viewModel::load)
                styles.styles.forEach { style ->
                    val background = if (style == selected) Blush else Blush.copy(alpha = 0.3f)
                    StyleRow(
                        style,
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(background)
                            .selectable(selected = style == selected, role = Role.RadioButton) {
                                onSelect(style.code)
                                expanded = false
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun StyleRow(style: TravelStyleUi?, modifier: Modifier, trailing: @Composable () -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (style != null) AsyncImage(model = style.iconUri, contentDescription = null, modifier = Modifier.size(40.dp))
        Text(stringResource(style?.nameRes ?: R.string.profile_not_specified), Modifier.weight(1f))
        trailing()
    }
}
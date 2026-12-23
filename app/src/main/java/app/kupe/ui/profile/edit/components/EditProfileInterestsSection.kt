package app.kupe.ui.profile.edit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.ui.auth.MAX_TRAVEL_INTERESTS
import app.kupe.ui.auth.TravelInterestViewModel
import app.kupe.ui.auth.register.travel_interests_step.TravelInterestUi
import app.kupe.ui.auth.register.travel_interests_step.components.TravelInterestTile
import app.kupe.ui.components.HintText
import coil3.compose.AsyncImage

@Composable
fun EditProfileInterestsSection(selected: Set<String>, viewModel: TravelInterestViewModel, onToggle: (String) -> Unit) {
    val interests by viewModel.state.collectAsStateWithLifecycle()
    val limitReached = selected.size >= MAX_TRAVEL_INTERESTS
    EditProfileEditableSection(
        title = stringResource(R.string.profile_travel_interests),
        summary = {
            if (selected.isEmpty()) Text(stringResource(R.string.edit_profile_none))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TravelInterestUi.entries.filter { it.code in selected }.forEach {
                    Column(Modifier.width(68.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        AsyncImage(model = it.iconUri, contentDescription = null, modifier = Modifier.size(40.dp))
                        Text(stringResource(it.nameRes), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        },
        editor = {
            if (interests.loading || interests.error) EditProfileLoadFallback(interests.loading, viewModel::load)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 400.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(interests.interests, key = { it.code }) { interest ->
                    val isSelected = interest.code in selected
                    TravelInterestTile(interest, isSelected, isSelected || !limitReached) { onToggle(interest.code) }
                }
            }
            if (limitReached) HintText(stringResource(R.string.interests_limit, MAX_TRAVEL_INTERESTS))
        },
    )
}
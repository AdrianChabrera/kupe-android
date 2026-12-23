package app.kupe.ui.profile.edit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Flags
import app.kupe.ui.auth.CountrySearchViewModel
import app.kupe.ui.auth.RemoveIcon
import app.kupe.ui.auth.SearchPicker
import app.kupe.ui.auth.SelectedItemRow
import app.kupe.ui.profile.edit.EditProfileState
import app.kupe.ui.profile.edit.EditProfileViewModel

@Composable
fun EditProfileCountrySection(state: EditProfileState, search: CountrySearchViewModel, viewModel: EditProfileViewModel) {
    val searchState by search.state.collectAsStateWithLifecycle()
    val locale = currentLocale()
    LaunchedEffect(locale) { search.onLocaleChange(locale) }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        EditProfileSectionLabel(stringResource(R.string.profile_lives_in))
        state.country?.let {
            SelectedItemRow(
                label = it.displayName(locale),
                flagUrl = Flags.forCountry(it.iso2),
                removeIcon = RemoveIcon,
                onRemove = { viewModel.selectCountry(null) },
            )
        }
        SearchPicker(
            state = searchState,
            results = searchState.results,
            onQueryChange = search::onQueryChange,
            onSelect = { viewModel.selectCountry(it); search.onQueryChange("") },
            itemKey = { it.id },
            itemLabel = { it.displayName(locale) },
            itemFlag = { Flags.forCountry(it.iso2) },
            modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
        )
    }
}
package app.kupe.ui.profile.edit.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import app.kupe.ui.auth.LanguageSearchViewModel
import app.kupe.ui.auth.MAX_LANGUAGES
import app.kupe.ui.auth.SearchPicker
import app.kupe.ui.auth.register.languages_step.LanguageReorderList
import app.kupe.ui.components.HintText
import app.kupe.ui.profile.edit.EditProfileState
import app.kupe.ui.profile.edit.EditProfileViewModel

@Composable
fun EditProfileLanguagesSection(state: EditProfileState, search: LanguageSearchViewModel, viewModel: EditProfileViewModel) {
    val searchState by search.state.collectAsStateWithLifecycle()
    val locale = currentLocale()
    LaunchedEffect(locale) { search.onLocaleChange(locale) }
    EditProfileEditableSection(
        title = stringResource(R.string.profile_languages),
        summary = {
            if (state.languages.isEmpty()) Text(stringResource(R.string.edit_profile_none))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                state.languages.forEach { Text(it.displayName(locale), style = MaterialTheme.typography.bodyMedium) }
            }
        },
        editor = {
            if (searchState.query.isBlank() && state.languages.isNotEmpty()) {
                if (state.languages.size > 1) HintText(stringResource(R.string.languages_order_hint))
                LanguageReorderList(state.languages, viewModel::moveLanguage, viewModel::removeLanguage)
            }
            if (state.languages.size >= MAX_LANGUAGES) {
                HintText(stringResource(R.string.languages_limit, MAX_LANGUAGES))
            } else {
                SearchPicker(
                    state = searchState,
                    results = searchState.results.filter { r -> state.languages.none { it.id == r.id } },
                    onQueryChange = search::onQueryChange,
                    onSelect = { viewModel.addLanguage(it); search.onQueryChange("") },
                    itemKey = { it.id },
                    itemLabel = { it.displayName(locale) },
                    itemFlag = { Flags.forLanguage(it.code) },
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false).heightIn(max = 280.dp),
                )
            }
        },
    )
}
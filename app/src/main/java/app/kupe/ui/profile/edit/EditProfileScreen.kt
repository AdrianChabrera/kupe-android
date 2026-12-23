package app.kupe.ui.profile.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.ui.auth.*
import app.kupe.ui.auth.register.travel_style_step.TravelStyleViewModel
import app.kupe.ui.components.*
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainNavigationBarClearance
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.profile.edit.components.EditProfileCountrySection
import app.kupe.ui.profile.edit.components.EditProfileInterestsSection
import app.kupe.ui.profile.edit.components.EditProfileLanguagesSection
import app.kupe.ui.profile.edit.components.EditProfileTravelStyleSection
import app.kupe.ui.theme.Coral

@Composable
fun EditProfileScreen(
    viewModel: EditProfileViewModel,
    countrySearchViewModel: CountrySearchViewModel,
    languageSearchViewModel: LanguageSearchViewModel,
    stylesViewModel: TravelStyleViewModel,
    interestsViewModel: TravelInterestViewModel,
    onBack: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) { if (state.saved) onBack() }

    MainScaffold(current = MainDestination.Profile, onNavigate = onNavigate) {
        Column(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .navigationBarsPadding()
                .padding(bottom = MainNavigationBarClearance),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            KupeTopBar(
                title = stringResource(R.string.edit_profile_title),
                onBack = onBack,
                backEnabled = !state.saving,
            )
            when {
                state.loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally), color = Coral)
                !state.loaded -> {
                    Text(stringResource(state.errorRes ?: R.string.error_generic))
                    KupeButton(stringResource(R.string.action_retry), viewModel::load, Modifier.fillMaxWidth())
                }
                else -> {
                    KupeTextField(
                        label = stringResource(R.string.label_username),
                        value = state.username,
                        onValueChange = viewModel::onUsernameChange,
                        error = state.usernameErrorRes?.let { stringResource(it) },
                    )
                    KupeTextField(
                        label = stringResource(R.string.label_bio),
                        value = state.bio,
                        onValueChange = viewModel::onBioChange,
                        singleLine = false,
                        minLines = 5,
                        labelTrailing = stringResource(R.string.bio_counter, state.bio.length, MAX_BIO_LENGTH),
                    )
                    EditProfileTravelStyleSection(state.travelStyleCode, stylesViewModel, viewModel::selectTravelStyle)
                    EditProfileCountrySection(state, countrySearchViewModel, viewModel)
                    EditProfileInterestsSection(state.travelInterestCodes, interestsViewModel, viewModel::toggleTravelInterest)
                    EditProfileLanguagesSection(state, languageSearchViewModel, viewModel)
                    state.errorRes?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                    KupeButton(
                        text = stringResource(R.string.edit_profile_save),
                        onClick = viewModel::save,
                        modifier = Modifier.fillMaxWidth(),
                        loading = state.saving,
                        enabled = !state.saving,
                        trailingIcon = Icons.Outlined.Save,
                    )
                }
            }
        }
    }
}

package app.kupe.ui.auth.register.bio_step

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.ui.auth.MAX_BIO_LENGTH
import app.kupe.ui.auth.RegistrationViewModel
import app.kupe.ui.components.AppLogoPlaceholder
import app.kupe.ui.components.HintText
import app.kupe.ui.components.KupeTextField
import app.kupe.ui.components.NavigationFooter
import app.kupe.ui.components.OptionalTag
import app.kupe.ui.components.RegistrationScaffold

@Composable
fun BioScreen(viewModel: RegistrationViewModel, onBack: () -> Unit, onNext: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    BackHandler(onBack = onBack)

    RegistrationScaffold(
        step = 3,
        footer = {
            NavigationFooter(onBack = onBack, onNext = onNext)
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AppLogoPlaceholder()
            Text(stringResource(R.string.bio_prompt), style = MaterialTheme.typography.bodyMedium)
            OptionalTag()
            KupeTextField(
                label = stringResource(R.string.label_bio),
                value = state.bio,
                onValueChange = viewModel::onBioChange,
                singleLine = false,
                minLines = 4,
                labelTrailing = stringResource(R.string.bio_counter, state.bio.length, MAX_BIO_LENGTH),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            )
            HintText(stringResource(R.string.bio_hint))
        }
    }
}

package app.kupe.ui.home

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.ui.components.KupeButton
import app.kupe.ui.components.KupeButtonStyle
import app.kupe.ui.map.components.KupeMap
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.Ink

@Composable
fun HomeScreen(
    onCreateTrip: () -> Unit,
    onLogout: () -> Unit,
    onNavigate: (MainDestination) -> Unit,
) {
    MainScaffold(current = MainDestination.Map, onNavigate = onNavigate) {
        KupeMap(modifier = Modifier.fillMaxSize())

        FilledIconButton(
            onClick = onCreateTrip,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .systemBarsPadding()
                .padding(16.dp)
                .size(52.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = Coral,
                contentColor = Ink,
            ),
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.action_create_trip),
                modifier = Modifier.size(28.dp),
            )
        }

        KupeButton(
            text = stringResource(R.string.action_logout),
            onClick = onLogout,
            style = KupeButtonStyle.Neutral,
            modifier = Modifier
                .align(Alignment.TopStart)
                .systemBarsPadding()
                .padding(16.dp),
        )
    }
}
package app.kupe.ui.profile

import androidx.compose.runtime.Composable
import app.kupe.ui.common.WorkInProgress
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainScaffold

// TODO: replace the placeholder with the real profile screen.
@Composable
fun ProfileScreen(onNavigate: (MainDestination) -> Unit) {
    MainScaffold(current = MainDestination.Profile, onNavigate = onNavigate) {
        WorkInProgress()
    }
}
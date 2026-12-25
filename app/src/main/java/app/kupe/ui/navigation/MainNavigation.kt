package app.kupe.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.FieldSurface
import app.kupe.ui.theme.Ink

val MainNavigationBarClearance = 96.dp

enum class MainDestination(
    val route: String,
    val icon: ImageVector,
    @StringRes val labelRes: Int,
    val iconRotation: Float = 0f,
) {
    Map(Routes.HOME, Icons.Filled.Map, R.string.nav_map),
    Trips(Routes.TRIPS, Icons.Filled.Flight, R.string.nav_trips, iconRotation = 45f),
    Profile(Routes.PROFILE, Icons.Filled.Person, R.string.nav_profile),
}

@Composable
fun MainScaffold(
    current: MainDestination,
    onNavigate: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
    onReselect: () -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize()) {
        content()
        KupeNavigationBar(
            current = current,
            onNavigate = onNavigate,
            onReselect = onReselect,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 16.dp),
        )
    }
}

@Composable
fun KupeNavigationBar(
    current: MainDestination,
    onNavigate: (MainDestination) -> Unit,
    modifier: Modifier = Modifier,
    onReselect: () -> Unit = {},
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = FieldSurface,
        shadowElevation = 8.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainDestination.entries.forEach { destination ->
                NavBarItem(
                    destination = destination,
                    selected = destination == current,
                    onClick = { if (destination != current) onNavigate(destination) else onReselect() },
                )
            }
        }
    }
}

@Composable
private fun NavBarItem(destination: MainDestination, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(if (selected) Blush else FieldSurface)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = destination.icon,
            contentDescription = stringResource(destination.labelRes),
            tint = if (selected) Ink else Ink.copy(alpha = 0.7f),
            modifier = Modifier.size(40.dp).rotate(destination.iconRotation),
        )
    }
}
package app.kupe.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.ProfileInfoResponse
import app.kupe.data.remote.ProfileStatsResponse
import app.kupe.ui.components.KupeButton
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainNavigationBarClearance
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.profile.components.ProfileDetailsCard
import app.kupe.ui.profile.components.ProfileStatsRow
import app.kupe.ui.profile.components.WorldExplored
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.PlaceholderGrey
import app.kupe.ui.theme.PlaceholderIcon
import app.kupe.ui.trips.list.LoadError
import app.kupe.utils.formatDestinationDate

@Composable
fun ProfileScreen(viewModel: ProfileViewModel, onNavigate: (MainDestination) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    val info = state.info
    val stats = state.stats
    val bottomPadding = MainNavigationBarClearance +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    MainScaffold(current = MainDestination.Profile, onNavigate = onNavigate) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding(),
        ) {
            when {
                info != null && stats != null -> ProfileContent(
                    info = info,
                    stats = stats,
                    bottomPadding = Modifier.padding(bottom = bottomPadding),
                    // TODO: navigate to the edit screen once the edit profile endpoint exists.
                    onEdit = {},
                    // TODO: open the Countrydex once it exists.
                    onCountrydex = {},
                )

                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = Coral,
                )

                else -> LoadError(
                    messageRes = state.errorRes ?: R.string.error_generic,
                    onRetry = viewModel::refresh,
                    bottomPadding = bottomPadding,
                )
            }
        }
    }
}

@Composable
private fun ProfileContent(
    info: ProfileInfoResponse,
    stats: ProfileStatsResponse,
    bottomPadding: Modifier,
    onEdit: () -> Unit,
    onCountrydex: () -> Unit,
) {
    val locale = currentLocale()
    val datePattern = stringResource(R.string.profile_date_pattern)
    val memberSince = remember(info.memberSince, datePattern, locale) {
        formatDestinationDate(info.memberSince, datePattern, locale)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(top = 12.dp)
                .then(bottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AvatarPlaceholder(username = info.username)
            Text(
                text = info.username,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            ProfileStatsRow(stats)
            if (!info.bio.isNullOrBlank()) {
                Text(
                    text = info.bio,
                    style = MaterialTheme.typography.bodyLarge,
                    letterSpacing = 0.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            ProfileDetailsCard(info)
            Text(
                text = stringResource(R.string.profile_member_since, memberSince),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.fillMaxWidth(),
            )
            WorldExplored(percentage = stats.percentageOfWorldExplored)
            KupeButton(
                text = stringResource(R.string.profile_countrydex),
                onClick = onCountrydex,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
        }
        IconButton(
            onClick = onEdit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 4.dp, end = 16.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.action_edit_profile),
            )
        }
    }
}

@Composable
private fun AvatarPlaceholder(username: String) {
    Box(
        modifier = Modifier
            .size(220.dp)
            .clip(CircleShape)
            .background(PlaceholderGrey),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Person,
            contentDescription = stringResource(R.string.profile_avatar, username),
            tint = PlaceholderIcon,
            modifier = Modifier.size(136.dp),
        )
    }
}

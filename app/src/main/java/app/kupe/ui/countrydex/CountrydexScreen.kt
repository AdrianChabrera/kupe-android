package app.kupe.ui.countrydex

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.kupe.R
import app.kupe.data.remote.CountrydexEntry
import app.kupe.ui.countrydex.components.COLLAPSED_HEIGHT
import app.kupe.ui.countrydex.components.CountryPanel
import app.kupe.ui.countrydex.components.CountryTile
import app.kupe.ui.navigation.MainDestination
import app.kupe.ui.navigation.MainNavigationBarClearance
import app.kupe.ui.navigation.MainScaffold
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.Coral
import app.kupe.ui.trips.list.LoadError
import kotlin.math.roundToInt

@Composable
fun CountrydexScreen(
    viewModel: CountrydexViewModel,
    onNavigate: (MainDestination) -> Unit,
    onBackToProfile: () -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }
    val entries = state.entries
    val bottomPadding = MainNavigationBarClearance +
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    MainScaffold(current = MainDestination.Profile, onNavigate = onNavigate, onReselect = onBackToProfile) {
        Box(
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding(),
        ) {
            when {
                !entries.isNullOrEmpty() -> CountrydexContent(entries, bottomPadding)
                state.isLoading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = Coral)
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
private fun CountrydexContent(entries: List<CountrydexEntry>, bottomPadding: Dp) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selected = entries.firstOrNull { it.countryId == selectedId }
        ?: entries.firstOrNull { it.visited }
        ?: entries.first()

    BackHandler(enabled = expanded) { expanded = false }

    val closeOnTap = Modifier.pointerInput(expanded) {
        if (expanded) detectTapGestures { expanded = false }
    }
    val progress = animateFloatAsState(
        targetValue = if (expanded) 1f else 0f,
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "panelProgress",
    )

    Column(Modifier.fillMaxSize().then(closeOnTap).padding(horizontal = 16.dp)) {
        Header(visited = entries.count { it.visited }, total = entries.size)
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val availableHeight = (maxHeight - bottomPadding).coerceAtLeast(150.dp)
            val panelWidth = min(maxWidth, (availableHeight - 100.dp).coerceAtLeast(90.dp) * (4f / 3f))

            val collapsedHeight = min(COLLAPSED_HEIGHT, panelWidth * (3f / 4f))

            Column(Modifier.fillMaxSize()) {
                Spacer(Modifier.height(collapsedHeight + 16.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.weight(1f),
                    userScrollEnabled = !expanded,
                    contentPadding = PaddingValues(bottom = bottomPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(entries, key = { it.countryId }) { entry ->
                        CountryTile(
                            entry = entry,
                            selected = entry.countryId == selected.countryId,
                            onClick = { selectedId = entry.countryId },
                        )
                    }
                }
            }
            CountryPanel(
                entries = entries,
                selectedIndex = entries.indexOf(selected),
                expanded = expanded,
                progress = progress,
                collapsedHeight = collapsedHeight,
                expandedHeight = availableHeight,
                onSelect = { selectedId = entries[it].countryId },
                onExpandedChange = { expanded = it },
                modifier = Modifier.align(Alignment.TopCenter).width(panelWidth),
            )
        }
    }
}

@Composable
private fun Header(visited: Int, total: Int) {
    val fraction = visited.toFloat() / total
    Column(Modifier.padding(top = 12.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.profile_countrydex),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(stringResource(R.string.countrydex_visited, visited, total))
            Text("${(fraction * 100).roundToInt()} %")
        }
        Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(Blush)) {
            Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().clip(CircleShape).background(Coral))
        }
    }
}

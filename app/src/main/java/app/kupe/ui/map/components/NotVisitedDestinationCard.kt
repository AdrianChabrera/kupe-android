package app.kupe.ui.map.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.ui.components.FlagImage
import app.kupe.ui.components.KupeButton
import app.kupe.ui.theme.Ink
import app.kupe.ui.theme.Rose50

internal val DestinationCardSurface = Rose50.copy(alpha = 0.92f)

@Composable
fun NotVisitedDestinationCard(
    title: String,
    visited: Boolean?,
    flagUrl: String?,
    onClose: () -> Unit,
    onCountryOverview: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = DestinationCardSurface,
        contentColor = Ink,
        shadowElevation = 4.dp,
    ) {
        Column(
            Modifier
                .statusBarsPadding()
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.action_close))
                }
            }
            if (visited != null) {
                Text(
                    text = stringResource(
                        if (visited) R.string.destination_travelled else R.string.destination_not_travelled
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, end = 8.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(Modifier.fillMaxWidth().padding(end = 8.dp)) {
                FlagImage(flagUrl, Modifier.align(Alignment.CenterStart))
                KupeButton(
                    text = stringResource(R.string.destination_country_overview),
                    onClick = onCountryOverview,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
        }
    }
}
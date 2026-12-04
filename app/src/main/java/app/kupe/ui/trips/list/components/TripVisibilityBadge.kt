package app.kupe.ui.trips.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.data.remote.TripVisibility
import app.kupe.ui.theme.Ink

@Composable
fun TripVisibilityBadge(visibility: TripVisibility?, modifier: Modifier = Modifier) {
    val isPublic = visibility == TripVisibility.Public
    Box(
        modifier = modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (isPublic) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
            contentDescription = stringResource(
                if (isPublic) R.string.trip_visibility_public else R.string.trip_visibility_private,
            ),
            tint = Ink,
            modifier = Modifier.size(18.dp),
        )
    }
}
package app.kupe.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.data.remote.ProfileStatsResponse
import app.kupe.ui.theme.Blush
import coil3.compose.AsyncImage

@Composable
fun ProfileStatsRow(stats: ProfileStatsResponse) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val cardModifier = Modifier.weight(1f).fillMaxHeight()
        StatCard(
            value = stats.numberOfTrips,
            label = pluralStringResource(R.plurals.profile_trips, stats.numberOfTrips),
            iconUri = "file:///android_asset/profile/profile-trips.svg",
            modifier = cardModifier,
        )
        StatCard(
            value = stats.numberOfCountries,
            label = pluralStringResource(R.plurals.profile_countries, stats.numberOfCountries),
            iconUri = "file:///android_asset/profile/profile-countries.svg",
            modifier = cardModifier,
        )
        StatCard(
            value = stats.totalTravelDays,
            label = pluralStringResource(R.plurals.profile_travel_days, stats.totalTravelDays),
            iconUri = "file:///android_asset/profile/profile-days.svg",
            modifier = cardModifier,
        )
    }
}

@Composable
private fun StatCard(
    value: Int,
    label: String,
    iconUri: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Blush)
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 4.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = value.toString(), style = MaterialTheme.typography.headlineSmall)
            AsyncImage(
                model = iconUri,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            textAlign = TextAlign.Center,
        )
    }
}

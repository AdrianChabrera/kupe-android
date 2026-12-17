package app.kupe.ui.trips.form.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Flags
import app.kupe.ui.components.FlagImage
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.ErrorRed
import app.kupe.ui.trips.form.DraftDestination
import app.kupe.utils.formatDestinationDate
import app.kupe.utils.toIsoDate

@Composable
fun DestinationEditCard(
    destination: DraftDestination,
    onEditDates: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val locale = currentLocale()
    val datePattern = stringResource(R.string.destination_date_pattern_short)
    val dates = remember(destination.startDate, destination.endDate, datePattern, locale) {
        "${formatDestinationDate(destination.startDate.toIsoDate(), datePattern, locale)} - " +
                formatDestinationDate(destination.endDate.toIsoDate(), datePattern, locale)
    }
    val label = destination.place.displayLabel(locale)

    Surface(
        color = Blush,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(modifier = Modifier.fillMaxWidth().padding(start = 18.dp, top = 12.dp, end = 8.dp, bottom = 8.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(end = 40.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = dates,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                FlagImage(Flags.forCountry(destination.place.countryIso2))
                Spacer(Modifier.height(4.dp))
            }
            IconButton(
                onClick = onEditDates,
                enabled = enabled,
                modifier = Modifier.align(Alignment.TopEnd).size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(R.string.edit_destination_title),
                    modifier = Modifier.size(22.dp),
                )
            }
            IconButton(
                onClick = onRemove,
                enabled = enabled,
                modifier = Modifier.align(Alignment.BottomEnd).size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.remove_item, label),
                    tint = ErrorRed,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

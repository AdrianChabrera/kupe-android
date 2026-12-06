package app.kupe.ui.trips.detail.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.TripDetailResponse
import app.kupe.ui.components.KupeBackButton
import app.kupe.ui.theme.Coral
import app.kupe.utils.formatTripDates

@Composable
fun TripDetailTopBar(trip: TripDetailResponse?, onBack: () -> Unit, onEdit: () -> Unit) {
    val locale = currentLocale()
    val dates = remember(trip?.startDate, trip?.endDate, locale) {
        formatTripDates(trip?.startDate, trip?.endDate, locale)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KupeBackButton(onClick = onBack)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
            Text(
                text = trip?.name.orEmpty(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = Coral,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (dates != null) {
                Text(
                    text = dates,
                    fontSize = 18.sp,
                    fontStyle = FontStyle.Italic,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        }
        IconButton(onClick = onEdit) {
            Icon(
                imageVector = Icons.Outlined.Edit,
                contentDescription = stringResource(R.string.action_edit_trip),
            )
        }
    }
}
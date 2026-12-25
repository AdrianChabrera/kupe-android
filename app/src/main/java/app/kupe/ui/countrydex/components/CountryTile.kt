package app.kupe.ui.countrydex.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.CountrydexEntry
import app.kupe.ui.countrydex.UNKNOWN
import app.kupe.ui.countrydex.dexLabel
import app.kupe.ui.countrydex.localizedName
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.NeutralGrey
import app.kupe.ui.trips.list.components.FlagBubble

@Composable
internal fun CountryTile(entry: CountrydexEntry, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .clip(shape)
            .background(if (entry.visited) Color.White else Color.Transparent)
            .then(if (selected) Modifier.border(2.dp, Coral, shape) else Modifier)
            .selectable(selected = selected, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CountryBubble(entry, size = 68.dp)
        Text(
            text = if (entry.visited) entry.localizedName(currentLocale()) else UNKNOWN,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(text = entry.dexLabel, fontSize = 11.sp)
    }
}

@Composable
internal fun CountryBubble(entry: CountrydexEntry, size: Dp) {
    if (entry.visited) {
        val border = if (entry.iso2.equals("NP", ignoreCase = true)) Modifier
        else Modifier.border(1.dp, NeutralGrey, CircleShape)
        FlagBubble(entry.iso2, modifier = border, size = size)
    } else {
        Box(Modifier.size(size).clip(CircleShape).background(Blush), contentAlignment = Alignment.Center) {
            Text("?", fontSize = (size.value * 0.4f).sp, fontWeight = FontWeight.Bold)
        }
    }
}

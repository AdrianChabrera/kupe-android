package app.kupe.ui.trips.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.data.remote.Flags
import app.kupe.ui.theme.Ink
import coil3.compose.AsyncImage

private const val MAX_FLAGS = 4
private val FLAG_OVERLAP = 8.dp
private val FLAG_SIZE = 26.dp

@Composable
fun TripFlags(countryCodes: List<String>, modifier: Modifier = Modifier) {
    if (countryCodes.isEmpty()) return
    val shown = countryCodes.take(MAX_FLAGS)
    val extra = countryCodes.size - shown.size
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(-FLAG_OVERLAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shown.forEach { FlagBubble(it) }
        if (extra > 0) ExtraCountriesBubble(extra)
    }
}

@Composable
fun FlagBubble(countryCode: String, modifier: Modifier = Modifier, size: Dp = FLAG_SIZE) {
    val isNepal = countryCode.equals("NP", ignoreCase = true)

    Box(
        modifier = modifier
            .size(size)
            .then(if (isNepal) Modifier else Modifier.clip(CircleShape)),
        contentAlignment = Alignment.Center,
    ) {
        AsyncImage(
            model = Flags.forCountrySquare(countryCode),
            contentDescription = null,
            contentScale = if (isNepal) ContentScale.Fit else ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun ExtraCountriesBubble(extra: Int) {
    Box(
        modifier = Modifier
            .size(FLAG_SIZE)
            .clip(CircleShape)
            .background(Ink),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "+$extra", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

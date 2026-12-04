package app.kupe.ui.trips.list.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.Ink

private val BannerShape = GenericShape { size, _ ->
    moveTo(0f, 0f)
    lineTo(size.width, 0f)
    lineTo(size.width * 0.78f, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun TripTitleBanner(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth(0.92f)
            .clip(BannerShape)
            .background(Blush.copy(alpha = 0.7f))
            .padding(start = 8.dp, top = 6.dp, bottom = 6.dp, end = 36.dp),
    ) {
        Text(
            text = name,
            color = Ink,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
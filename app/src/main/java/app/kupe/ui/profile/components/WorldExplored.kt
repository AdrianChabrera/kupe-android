package app.kupe.ui.profile.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.Coral
import coil3.compose.AsyncImage

private const val EARTH_URI = "file:///android_asset/profile/profile-earth.svg"

@Composable
fun WorldExplored(percentage: Double) {
    val locale = currentLocale()
    val fraction = (percentage / 100).toFloat().coerceIn(0f, 1f)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 250.dp)
                .fillMaxWidth()
                .aspectRatio(1f),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val inset = 1.dp.toPx()
                val bounds = Rect(inset, inset, size.width - inset, size.height - inset)
                clipPath(Path().apply { addOval(bounds) }) {
                    val fillHeight = bounds.height * fraction
                    drawRect(
                        color = Blush,
                        topLeft = Offset(bounds.left, bounds.bottom - fillHeight),
                        size = Size(bounds.width, fillHeight),
                    )
                }
            }
            AsyncImage(
                model = EARTH_URI,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format(locale, "%.1f%%", percentage),
                color = Coral,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = stringResource(R.string.profile_world_explored),
                fontSize = 16.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

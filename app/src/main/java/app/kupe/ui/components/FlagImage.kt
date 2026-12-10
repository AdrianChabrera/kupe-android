package app.kupe.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import app.kupe.ui.theme.Coral
import coil3.compose.AsyncImage

@Composable
fun FlagImage(url: String?, modifier: Modifier = Modifier, size: DpSize = DpSize(36.dp, 27.dp)) {
    val fallback = rememberVectorPainter(Icons.Default.Language)
    val isNepal = url?.contains("/np.", ignoreCase = true) == true

    Box(
        modifier = modifier
            .size(size)
            .then(if (isNepal) Modifier else Modifier.clip(RoundedCornerShape(4.dp))),
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                error = fallback,
            )
        } else {
            Icon(
                Icons.Default.Language,
                contentDescription = null,
                tint = Coral,
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

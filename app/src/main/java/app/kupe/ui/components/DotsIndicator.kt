package app.kupe.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.kupe.ui.theme.Coral

@Composable
fun DotsIndicator(
    count: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
    description: String? = null,
) {
    Row(
        modifier = if (description != null) modifier.semantics { contentDescription = description } else modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val active = index == selectedIndex
            val width by animateDpAsState(if (active) 24.dp else 8.dp, label = "dotWidth")
            Box(
                Modifier
                    .width(width)
                    .height(8.dp)
                    .clip(CircleShape)
                    .then(if (active) Modifier.background(Coral) else Modifier.border(1.dp, Coral, CircleShape)),
            )
        }
    }
}

@Composable
fun VerticalDotsIndicator(
    count: Int,
    selectedIndex: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        repeat(count) { index ->
            val active = index == selectedIndex
            val height by animateDpAsState(if (active) 18.dp else 6.dp, label = "dotHeight")
            Box(
                Modifier
                    .width(6.dp)
                    .height(height)
                    .clip(CircleShape)
                    .then(if (active) Modifier.background(Coral) else Modifier.border(1.dp, Coral, CircleShape)),
            )
        }
    }
}

package app.kupe.ui.auth.register.travel_interests_step.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.ui.auth.register.travel_interests_step.TravelInterestUi
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.FieldSurface
import coil3.compose.AsyncImage

private val TileHeight = 128.dp
private val IconSize = 56.dp

@Composable
fun TravelInterestTile(
    interest: TravelInterestUi,
    selected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(TileHeight)
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(if (selected) Blush else FieldSurface)
            .then(if (selected) Modifier else Modifier.border(1.dp, Blush, shape))
            .toggleable(value = selected, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() })
            .padding(horizontal = 4.dp),
    ) {
        AsyncImage(
            model = interest.iconUri,
            contentDescription = null,
            modifier = Modifier.align(Alignment.Center).offset(y = (-6).dp).size(IconSize),
        )
        Text(
            text = stringResource(interest.nameRes),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(Alignment.BottomCenter).offset(y = (-2).dp).padding(bottom = 6.dp),
        )
    }
}
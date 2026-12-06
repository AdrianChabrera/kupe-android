package app.kupe.ui.trips.detail.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.R
import app.kupe.data.remote.TripDestinationResponse
import app.kupe.ui.theme.Coral
import app.kupe.ui.theme.Ink

private val ChipHeight = 28.dp

@Composable
fun DestinationChips(
    destinations: List<TripDestinationResponse>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onAddDestinations: () -> Unit,
    screenPadding: Dp,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedIndex) {
        val info = listState.layoutInfo
        val item = info.visibleItemsInfo.firstOrNull { it.index == selectedIndex }
        val fullyVisible = item != null &&
                item.offset >= info.viewportStartOffset &&
                item.offset + item.size <= info.viewportEndOffset
        if (!fullyVisible) {
            listState.animateScrollToItem(selectedIndex, scrollOffset = -(info.viewportSize.width / 4))
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = screenPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(destinations, key = { _, d -> d.id }) { index, destination ->
            DestinationChip(
                text = destination.placeName,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
            )
        }
        item(key = "add-destination") {
            Box(
                modifier = Modifier
                    .size(ChipHeight)
                    .clip(CircleShape)
                    .border(1.dp, Coral, CircleShape)
                    .clickable(role = Role.Button, onClick = onAddDestinations),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_destination_title),
                    tint = Coral,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun DestinationChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    val container by animateColorAsState(if (selected) Coral else Color.Transparent, label = "chipContainer")
    Box(
        modifier = Modifier
            .widthIn(min = 112.dp, max = 200.dp)
            .height(ChipHeight)
            .clip(shape)
            .background(container)
            .border(1.dp, Coral, shape)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            color = Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
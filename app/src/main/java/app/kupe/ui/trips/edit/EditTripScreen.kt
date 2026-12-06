package app.kupe.ui.trips.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.kupe.ui.common.WorkInProgress
import app.kupe.ui.components.KupeBackButton

@Composable
fun EditTripScreen(onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        WorkInProgress()
        KupeBackButton(
            onClick = onBack,
            modifier = Modifier.statusBarsPadding().padding(start = 12.dp, top = 4.dp),
        )
    }
}

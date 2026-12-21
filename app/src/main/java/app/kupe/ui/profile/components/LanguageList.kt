package app.kupe.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Language
import app.kupe.ui.theme.Blush

private const val VISIBLE_LANGUAGES = 4
private val LanguageLineHeight = 20.sp

@Composable
fun LanguageList(codes: List<String>) {
    val locale = currentLocale()
    val scrollState = rememberScrollState()
    val lineHeight = with(LocalDensity.current) { LanguageLineHeight.toDp() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(lineHeight * VISIBLE_LANGUAGES),
    ) {
        if (codes.isEmpty()) {
            NotSpecified(Modifier.align(Alignment.TopCenter))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                codes.forEach { code ->
                    Text(
                        text = Language(id = "", code = code).displayName(locale),
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = LanguageLineHeight,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.height(lineHeight),
                    )
                }
            }
        }
        if (scrollState.canScrollForward) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(lineHeight / 2)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Blush))),
            )
        }
    }
}

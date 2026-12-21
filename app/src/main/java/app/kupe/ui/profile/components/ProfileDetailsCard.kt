package app.kupe.ui.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.kupe.R
import app.kupe.core.locale.currentLocale
import app.kupe.data.remote.Country
import app.kupe.data.remote.Flags
import app.kupe.data.remote.ProfileInfoResponse
import app.kupe.ui.auth.register.travel_interests_step.TravelInterestUi
import app.kupe.ui.auth.register.travel_style_step.TravelStyleUi
import app.kupe.ui.theme.Blush
import app.kupe.ui.theme.CoralSoft
import coil3.compose.AsyncImage

private const val INTERESTS_PER_ROW = 4
private val FlagSize = 88.dp
private val StyleIconSize = 72.dp
private val InterestIconSize = 28.dp

@Composable
fun ProfileDetailsCard(info: ProfileInfoResponse) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Blush),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            val sectionModifier = Modifier.weight(1f).fillMaxHeight()
            LivesInSection(info.countryCode, sectionModifier.background(CoralSoft))
            VerticalDivider(color = CoralSoft)
            TravelStyleSection(info.travelStyleCode, sectionModifier)
            VerticalDivider(color = CoralSoft)
            Section(title = stringResource(R.string.profile_languages), modifier = sectionModifier) {
                LanguageList(info.languagesCodes)
            }
        }
        HorizontalDivider(color = CoralSoft)
        TravelInterests(info.travelInterestsCodes)
    }
}

@Composable
private fun Section(title: String, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        content()
    }
}

@Composable
private fun LivesInSection(countryCode: String?, modifier: Modifier) {
    val locale = currentLocale()
    Section(title = stringResource(R.string.profile_lives_in), modifier = modifier) {
        val flag = countryCode?.let(Flags::forCountrySquare)
        Box(
            modifier = Modifier.fillMaxWidth().weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            if (countryCode != null && flag != null) {
                AsyncImage(
                    model = flag,
                    contentDescription = Country("", countryCode, countryCode).displayName(locale),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .widthIn(max = FlagSize)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(CircleShape),
                )
            } else {
                NotSpecified()
            }
        }
    }
}

@Composable
private fun TravelStyleSection(styleCode: String?, modifier: Modifier) {
    Section(title = stringResource(R.string.profile_travel_style), modifier = modifier) {
        val style = styleCode?.let(TravelStyleUi::fromCode)
        if (style != null) {
            AsyncImage(
                model = style.iconUri,
                contentDescription = null,
                modifier = Modifier.size(StyleIconSize),
            )
            Text(
                text = stringResource(style.nameRes),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(style.profileSubtitleRes),
                fontSize = 10.sp,
                lineHeight = 12.sp,
                textAlign = TextAlign.Center,
            )
        } else {
            NotSpecified()
        }
    }
}

@Composable
private fun TravelInterests(codes: List<String>) {
    val interests = codes.mapNotNull(TravelInterestUi::fromCode).sortedBy { it.code }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.profile_travel_interests),
            style = MaterialTheme.typography.labelMedium,
        )
        if (interests.isEmpty()) {
            NotSpecified(Modifier.align(Alignment.CenterHorizontally))
        }
        interests.chunked(INTERESTS_PER_ROW).forEach { rowInterests ->
            Row(modifier = Modifier.fillMaxWidth()) {
                rowInterests.forEach { interest ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        AsyncImage(
                            model = interest.iconUri,
                            contentDescription = null,
                            modifier = Modifier.size(InterestIconSize),
                        )
                        Text(
                            text = stringResource(interest.nameRes),
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                repeat(INTERESTS_PER_ROW - rowInterests.size) {
                    Spacer(Modifier.width(0.dp).weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun NotSpecified(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.profile_not_specified),
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

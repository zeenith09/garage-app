package io.github.zeenith09.garage.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.zeenith09.garage.R

// Instrument Sans is a variable font. Android does not reliably apply the weight to
// the wght axis on its own, so each weight sets it explicitly. Without this, Bold
// renders as Regular.
@OptIn(ExperimentalTextApi::class)
private fun instrumentSans(weight: FontWeight) = Font(
    R.font.instrument_sans,
    weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val InstrumentSans = FontFamily(
    instrumentSans(FontWeight.Normal),
    instrumentSans(FontWeight.Medium),
    instrumentSans(FontWeight.SemiBold),
    instrumentSans(FontWeight.Bold),
)

val IbmPlexMono = FontFamily(
    Font(R.font.ibm_plex_mono_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_mono_medium, FontWeight.Medium),
)

private fun TextStyle.sans() = copy(fontFamily = InstrumentSans)

private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge.sans(),
    displayMedium = base.displayMedium.sans(),
    displaySmall = base.displaySmall.sans(),
    headlineLarge = base.headlineLarge.sans().copy(fontWeight = FontWeight.SemiBold, fontSize = 34.sp, lineHeight = 38.sp),
    headlineMedium = base.headlineMedium.sans().copy(fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 34.sp),
    headlineSmall = base.headlineSmall.sans().copy(fontWeight = FontWeight.SemiBold),
    titleLarge = base.titleLarge.sans().copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.sans().copy(fontWeight = FontWeight.SemiBold),
    titleSmall = base.titleSmall.sans().copy(fontWeight = FontWeight.Medium),
    bodyLarge = base.bodyLarge.sans(),
    bodyMedium = base.bodyMedium.sans(),
    bodySmall = base.bodySmall.sans(),
    labelLarge = base.labelLarge.sans().copy(fontWeight = FontWeight.Medium),
    labelMedium = base.labelMedium.sans().copy(fontWeight = FontWeight.Medium),
    labelSmall = base.labelSmall.copy(fontFamily = IbmPlexMono, fontWeight = FontWeight.Medium, fontSize = 11.sp, letterSpacing = 1.sp),
)

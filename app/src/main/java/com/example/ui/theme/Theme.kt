package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AlifLightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = Color.White,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = SkyBlueDark,
    secondary = SunnyGold,
    onSecondary = DeepNavyText,
    secondaryContainer = SunnyGoldLight,
    onSecondaryContainer = DeepNavyText,
    tertiary = MintGreen,
    onTertiary = Color.White,
    tertiaryContainer = MintSoft,
    onTertiaryContainer = MintGreenDark,
    background = CreamBackground,
    onBackground = DeepNavyText,
    surface = SoftCloudSurface,
    onSurface = DeepNavyText,
    surfaceVariant = SoftLavenderSurface,
    onSurfaceVariant = MutedSlateText,
    error = GentleRed,
    onError = Color.White,
    errorContainer = GentleRedBg,
    onErrorContainer = GentleRed
)

val AlifShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AlifIqTheme(
    isBangla: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AlifLightColorScheme,
        typography = typographyForLanguage(isBangla = isBangla),
        shapes = AlifShapes,
        content = content
    )
}

package com.openlane.theblock.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = LinkDark,
    onPrimary = OpenlaneNavy,
    primaryContainer = ChipDark,
    onPrimaryContainer = White,
    secondary = White,
    onSecondary = OpenlaneNavy,
    secondaryContainer = ChipDark,
    onSecondaryContainer = White,
    tertiary = OpenlaneBlue,
    onTertiary = White,
    background = BackgroundDark,
    onBackground = TextDark,
    surface = SurfaceDark,
    onSurface = TextDark,
    surfaceVariant = SearchDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = BackgroundDark,
    surfaceContainerLow = SurfaceDark,
    surfaceContainer = SurfaceDark,
    surfaceContainerHigh = SearchDark,
    surfaceContainerHighest = SearchDark,
    outline = OutlineDark,
    outlineVariant = BorderDark,
    error = ErrorDark,
    onError = OpenlaneNavy,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
)

private val LightColorScheme = lightColorScheme(
    primary = OpenlaneNavy,
    onPrimary = White,
    primaryContainer = ChipLight,
    onPrimaryContainer = OpenlaneNavy,
    secondary = OpenlaneNavy,
    onSecondary = White,
    secondaryContainer = ChipLight,
    onSecondaryContainer = OpenlaneNavy,
    tertiary = OpenlaneBlue,
    onTertiary = White,
    background = BackgroundLight,
    onBackground = TextLight,
    surface = White,
    onSurface = TextLight,
    surfaceVariant = SearchLight,
    onSurfaceVariant = TextSecondaryLight,
    surfaceContainerLowest = White,
    surfaceContainerLow = White,
    surfaceContainer = White,
    surfaceContainerHigh = SearchLight,
    surfaceContainerHighest = ImageLight,
    outline = OutlineLight,
    outlineVariant = BorderLight,
    error = ErrorLight,
    onError = White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

@Immutable
data class ExtendedColors(
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val accent: Color,
    val link: Color,
    val brandMark: Color,
    val loginHero: Color,
    val onLoginHero: Color,
    val loginHeroSubtitle: Color,
    val onPill: Color,
)

private val LightExtendedColors = ExtendedColors(
    successContainer = SuccessContainerLight,
    onSuccessContainer = OnSuccessContainerLight,
    warning = WarningLight,
    accent = OpenlaneBlue,
    link = LinkLight,
    brandMark = OpenlaneNavy,
    loginHero = LoginHeroLight,
    onLoginHero = White,
    loginHeroSubtitle = LoginHeroSubtitle,
    onPill = White,
)

private val DarkExtendedColors = ExtendedColors(
    successContainer = SuccessContainerDark,
    onSuccessContainer = OnSuccessContainerDark,
    warning = WarningDark,
    accent = LinkDark,
    link = LinkDark,
    brandMark = White,
    loginHero = LoginHeroDark,
    onLoginHero = White,
    loginHeroSubtitle = LoginHeroSubtitle,
    onPill = White,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

@Composable
fun TheBlockAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default so the Openlane brand palette is always used
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    CompositionLocalProvider(LocalExtendedColors provides if (darkTheme) DarkExtendedColors else LightExtendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}

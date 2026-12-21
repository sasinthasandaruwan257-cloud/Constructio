package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.data.AppLanguage
import com.example.data.AppThemeMode

/**
 * Extended semantic color tokens tailored for the construction management dashboard,
 * complementing the standard Material 3 [ColorScheme] in both light and dark modes.
 */
@Immutable
data class ConstructionExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val info: Color,
    val onInfo: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val chartMaterials: Color,
    val chartLabor: Color,
    val chartTransport: Color,
    val chartEquipment: Color,
    val chartPermits: Color,
    val chartOther: Color,
    val heroScrimStart: Color,
    val heroScrimMid: Color,
    val heroScrimEnd: Color,
    val heroTitleMuted: Color,
    val heroMetricSurface: Color,
    val heroMetricBorder: Color,
    val heroMetricLabel: Color,
    val heroBadgeBg: Color,
    val heroBadgeBorder: Color,
    val heroBadgeText: Color,
    val heroTrack: Color,
    val heroSpent: Color,
    val heroRemaining: Color,
    val heroOverBudget: Color,
    val heroOverBudgetBar: Color
)

private val LightExtendedColors = ConstructionExtendedColors(
    success = SuccessGreen,
    onSuccess = Color.White,
    successContainer = SuccessGreenSoft,
    onSuccessContainer = SuccessGreenOnSoft,
    warning = SafetyAmber,
    onWarning = Color.White,
    warningContainer = SafetyAmberSoft,
    onWarningContainer = SafetyAmberOnSoft,
    info = InfoSteel,
    onInfo = Color.White,
    infoContainer = InfoSteelSoft,
    onInfoContainer = InfoSteelOnSoft,
    chartMaterials = ChartBlueLight,
    chartLabor = ChartAmberLight,
    chartTransport = ChartTealLight,
    chartEquipment = ChartIndigoLight,
    chartPermits = ChartCoralLight,
    chartOther = ChartSlateLight,
    heroScrimStart = HeroScrimStart,
    heroScrimMid = HeroScrimMid,
    heroScrimEnd = HeroScrimEnd,
    heroTitleMuted = HeroTitleMuted,
    heroMetricSurface = HeroMetricSurface,
    heroMetricBorder = HeroMetricBorder,
    heroMetricLabel = HeroMetricLabel,
    heroBadgeBg = HeroBadgeBg,
    heroBadgeBorder = HeroBadgeBorder,
    heroBadgeText = HeroBadgeText,
    heroTrack = HeroTrack,
    heroSpent = HeroSpent,
    heroRemaining = HeroRemaining,
    heroOverBudget = HeroOverBudget,
    heroOverBudgetBar = HeroOverBudgetBar
)

private val DarkExtendedColors = ConstructionExtendedColors(
    success = DarkSuccess,
    onSuccess = DarkOnSuccess,
    successContainer = DarkSuccessContainer,
    onSuccessContainer = DarkOnSuccessContainer,
    warning = DarkSecondary,
    onWarning = DarkOnSecondary,
    warningContainer = DarkSecondaryContainer,
    onWarningContainer = DarkOnSecondaryContainer,
    info = DarkInfo,
    onInfo = DarkOnInfo,
    infoContainer = DarkInfoContainer,
    onInfoContainer = DarkOnInfoContainer,
    chartMaterials = ChartBlueDark,
    chartLabor = ChartAmberDark,
    chartTransport = ChartTealDark,
    chartEquipment = ChartIndigoDark,
    chartPermits = ChartCoralDark,
    chartOther = ChartSlateDark,
    heroScrimStart = HeroScrimStart,
    heroScrimMid = HeroScrimMid,
    heroScrimEnd = HeroScrimEnd,
    heroTitleMuted = HeroTitleMuted,
    heroMetricSurface = HeroMetricSurface,
    heroMetricBorder = HeroMetricBorder,
    heroMetricLabel = HeroMetricLabel,
    heroBadgeBg = HeroBadgeBg,
    heroBadgeBorder = HeroBadgeBorder,
    heroBadgeText = HeroBadgeText,
    heroTrack = HeroTrack,
    heroSpent = HeroSpent,
    heroRemaining = HeroRemaining,
    heroOverBudget = HeroOverBudget,
    heroOverBudgetBar = HeroOverBudgetBar
)

val LocalConstructionColors = staticCompositionLocalOf { LightExtendedColors }

val MaterialTheme.constructionColors: ConstructionExtendedColors
    @Composable
    @ReadOnlyComposable
    get() = LocalConstructionColors.current

val ConstructionLightColorScheme: ColorScheme = lightColorScheme(
    primary = SlateNavy,
    onPrimary = Color.White,
    primaryContainer = SlateNavySoft,
    onPrimaryContainer = SlateNavyOnSoft,
    secondary = SafetyAmber,
    onSecondary = Color.White,
    secondaryContainer = SafetyAmberSoft,
    onSecondaryContainer = SafetyAmberOnSoft,
    tertiary = SiteTeal,
    onTertiary = Color.White,
    tertiaryContainer = SiteTealSoft,
    onTertiaryContainer = SiteTealOnSoft,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedSoft,
    onErrorContainer = AlertRedOnSoft,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary,
    scrim = LightScrim
)

val ConstructionDarkColorScheme: ColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary,
    scrim = DarkScrim
)

@Composable
fun ConstructionManagerTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.SI,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        isDark -> ConstructionDarkColorScheme
        else -> ConstructionLightColorScheme
    }

    val extendedColors = if (isDark) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    CompositionLocalProvider(LocalConstructionColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(useSinhalaFont = language == AppLanguage.SI),
            shapes = ConstructionShapes,
            content = content
        )
    }
}

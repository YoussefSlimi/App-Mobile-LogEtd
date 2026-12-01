package isimm.ing12.logetdmobile.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/* Dark scheme — mirrors the web default (black marble, gold, white). */
private val RimberioDarkColorScheme = darkColorScheme(
    primary = RimberioGold,
    onPrimary = RimberioHeader,
    primaryContainer = RimberioStatusPendingBg,
    onPrimaryContainer = RimberioGoldHover,
    secondary = RimberioGoldHover,
    onSecondary = RimberioHeader,
    secondaryContainer = RimberioChipDark,
    onSecondaryContainer = RimberioInkDark,
    tertiary = RimberioGoldDeep,
    onTertiary = RimberioInkDark,
    background = RimberioHeader,
    onBackground = RimberioInkDark,
    surface = RimberioChipDark,
    onSurface = RimberioInkDark,
    surfaceVariant = RimberioSurfaceMuted,
    onSurfaceVariant = RimberioTextSecondary,
    outline = RimberioDivider,
    error = RimberioError,
    onError = RimberioHeader,
    errorContainer = RimberioErrorBg,
    onErrorContainer = RimberioError
)

/* Light scheme — mirrors the web light theme (paper, gold, ink). */
private val RimberioLightColorScheme = lightColorScheme(
    primary = Color(0xFFA9771D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF4E9D4),
    onPrimaryContainer = Color(0xFF8A6828),
    secondary = Color(0xFF8A6828),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE6D8),
    onSecondaryContainer = Color(0xFF2F2416),
    tertiary = Color(0xFF6E521C),
    background = Color(0xFFF7F4ED),
    onBackground = Color(0xFF2F2416),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF2F2416),
    surfaceVariant = Color(0xFFF0EBE0),
    onSurfaceVariant = Color(0xFF6A5D48),
    outline = Color(0x2B2F2416),
    error = Color(0xFFA3261B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFBE9E7),
    onErrorContainer = Color(0xFFA3261B)
)

@Composable
fun LogEtdMobileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is disabled to keep the Rimberio brand palette consistent.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = androidx.compose.ui.platform.LocalContext.current
            if (darkTheme) androidx.compose.material3.dynamicDarkColorScheme(context)
            else androidx.compose.material3.dynamicLightColorScheme(context)
        }

        darkTheme -> RimberioDarkColorScheme
        else -> RimberioLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

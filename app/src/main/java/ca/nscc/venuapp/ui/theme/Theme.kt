package ca.nscc.venuapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = AmpLight,
    secondary = Spotlight,
    tertiary = Sky,

    primaryContainer = Amp,
    onPrimaryContainer = Midnight,

    background = Midnight,
    surface = Harbour,

    onPrimary = Midnight,
    onSecondary = Color.Black,
    onTertiary = Midnight,

    onBackground = StageWhite,
    onSurface = StageWhite,
    onSurfaceVariant = Sky,
    outlineVariant = Sky.copy(alpha = 0.3f)
)

private val LightColorScheme = lightColorScheme(
    primary = Harbour,
    secondary = AmpDeep,
    tertiary = Spotlight,

    primaryContainer = AmpTint,
    onPrimaryContainer = Midnight,

    background = StageWhite,
    surface = Color.White,

    onPrimary = Color.White,
    onSecondary = Color.Black,
    onTertiary = Midnight,

    onBackground = Midnight,
    onSurface = Midnight,
    onSurfaceVariant = Harbour,
    outlineVariant = Harbour.copy(alpha = 0.2f)
)


    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */

@Composable
fun VenuAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
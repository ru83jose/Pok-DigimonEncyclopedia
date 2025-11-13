package self.interview.pokdigimonencyclopedia.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NoirColorScheme = darkColorScheme(
    primary = NoirOnSurface,
    onPrimary = NoirBackground,
    secondary = NoirSecondary,
    onSecondary = NoirBackground,
    background = NoirBackground,
    onBackground = NoirOnSurface,
    surface = NoirSurface,
    onSurface = NoirOnSurface,
    surfaceVariant = NoirSurfaceVariant,
    onSurfaceVariant = NoirOnSurface.copy(alpha = 0.72f),
    tertiary = NoirAccent,
    onTertiary = NoirBackground,
    outline = NoirOutline,
    outlineVariant = NoirOutline,
    surfaceTint = NoirOnSurface
)

@Composable
fun EncyclopediaTheme(content: @Composable () -> Unit) {
    val colorScheme = NoirColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EncyclopediaTypography,
        shapes = EncyclopediaShapes,
        content = content
    )
}


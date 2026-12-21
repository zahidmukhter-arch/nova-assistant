package app.nova.assistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// NOVA's silver/charcoal identity with restrained cool-blue accents.
// Deliberately avoids Android dynamic colours so the brand stays consistent.
private val LightScheme = lightColorScheme(
    primary = Color(0xFF526273),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCE4EB),
    onPrimaryContainer = Color(0xFF172431),
    secondary = Color(0xFF647889),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE1E8EE),
    onSecondaryContainer = Color(0xFF1D2A35),
    tertiary = Color(0xFF397D91),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD2EAF0),
    onTertiaryContainer = Color(0xFF092B35),
    background = Color(0xFFF3F6F8),
    onBackground = Color(0xFF18212A),
    surface = Color(0xFFF8FAFB),
    onSurface = Color(0xFF18212A),
    surfaceVariant = Color(0xFFE5EAEE),
    onSurfaceVariant = Color(0xFF4A5965),
    outline = Color(0xFF8796A2),
    outlineVariant = Color(0xFFD0D9E0),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFBAC8D4),
    onPrimary = Color(0xFF263542),
    primaryContainer = Color(0xFF405261),
    onPrimaryContainer = Color(0xFFE0E9EF),
    secondary = Color(0xFFAABBC8),
    onSecondary = Color(0xFF293945),
    secondaryContainer = Color(0xFF3B4D5A),
    onSecondaryContainer = Color(0xFFDDE7EE),
    tertiary = Color(0xFF8BC7D8),
    onTertiary = Color(0xFF073541),
    tertiaryContainer = Color(0xFF245565),
    onTertiaryContainer = Color(0xFFCDECF3),
    background = Color(0xFF10151A),
    onBackground = Color(0xFFE6ECF0),
    surface = Color(0xFF151C22),
    onSurface = Color(0xFFE6ECF0),
    surfaceVariant = Color(0xFF27323B),
    onSurfaceVariant = Color(0xFFBEC9D1),
    outline = Color(0xFF82919C),
    outlineVariant = Color(0xFF3A4650),
)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkScheme else LightScheme,
        content = content,
    )
}

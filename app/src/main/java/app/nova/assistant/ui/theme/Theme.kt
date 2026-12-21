package app.nova.assistant.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Approved NOVA identity: bright silver, white, charcoal and cool icy-blue.
private val NovaLight = lightColorScheme(
    primary = Color(0xFF397FAE),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCECF7),
    onPrimaryContainer = Color(0xFF123047),
    secondary = Color(0xFF526273),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE2E8ED),
    onSecondaryContainer = Color(0xFF202D38),
    tertiary = Color(0xFF54AFC8),
    onTertiary = Color(0xFF062B35),
    tertiaryContainer = Color(0xFFD8F2F8),
    onTertiaryContainer = Color(0xFF123A46),
    background = Color(0xFFF3F6F8),
    onBackground = Color(0xFF18212A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18212A),
    surfaceVariant = Color(0xFFE8EEF2),
    onSurfaceVariant = Color(0xFF52616D),
    outline = Color(0xFF9AAAB5),
    outlineVariant = Color(0xFFD5DEE4),
)

@Composable
fun NovaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NovaLight, content = content)
}

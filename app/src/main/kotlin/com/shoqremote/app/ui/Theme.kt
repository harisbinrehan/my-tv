package com.shoqremote.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.shoqremote.app.R

/** One look for the whole app: surfaces in three steps, hairline borders, text, and one accent used sparingly. */
data class AppTheme(
    val key: String,
    val name: String,
    val dark: Boolean,
    val background: Color,
    val panel: Color,
    val sheet: Color,
    val raised: Color,
    val line: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accent2: Color,
    val accentTop: Color,
    val accentBottom: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val padTop: Color,
    val padBottom: Color,
    val okTop: Color,
    val okBottom: Color,
    val okRing: Color,
)

/** The themes offered in Settings; the first is the original look. */
val AppThemes = listOf(
    AppTheme(
        "midnight", "Midnight", true,
        Color(0xFF09090B), Color(0xFF141417), Color(0xFF17171A), Color(0xFF1E1E22), Color(0xFF2A2A30),
        Color(0xFFF4F4F6), Color(0xFF8E8E98), Color(0xFF7C7CFF), Color(0xFF9AB8FF), Color(0xFF8C8CFF), Color(0xFF6560F2),
        Color(0xFF18181C), Color(0xFF121215), Color(0xFF222227), Color(0xFF151518), Color(0xFF2C2C33), Color(0xFF1B1B20), Color(0xFF34343C),
    ),
    AppTheme(
        "ocean", "Ocean", true,
        Color(0xFF06111C), Color(0xFF0C1A28), Color(0xFF0F1F2F), Color(0xFF142838), Color(0xFF1F3548),
        Color(0xFFEFF6FC), Color(0xFF8BA3B8), Color(0xFF38BDF8), Color(0xFF5EEAD4), Color(0xFF38BDF8), Color(0xFF0284C7),
        Color(0xFF0F2030), Color(0xFF0A1824), Color(0xFF16293A), Color(0xFF0D1C2A), Color(0xFF1C3246), Color(0xFF112333), Color(0xFF26415A),
    ),
    AppTheme(
        "emerald", "Emerald", true,
        Color(0xFF06110D), Color(0xFF0D1A15), Color(0xFF101F19), Color(0xFF152820), Color(0xFF1F362C),
        Color(0xFFEEF8F3), Color(0xFF8AA89A), Color(0xFF34D399), Color(0xFFA7F3D0), Color(0xFF34D399), Color(0xFF059669),
        Color(0xFF10201A), Color(0xFF0A1712), Color(0xFF172A22), Color(0xFF0E1C16), Color(0xFF1D3329), Color(0xFF12241C), Color(0xFF284638),
    ),
    AppTheme(
        "sunset", "Sunset", true,
        Color(0xFF120A07), Color(0xFF1C120E), Color(0xFF211511), Color(0xFF2A1B15), Color(0xFF3A271F),
        Color(0xFFFBF2EE), Color(0xFFB09A90), Color(0xFFFB923C), Color(0xFFFCA5A5), Color(0xFFFB923C), Color(0xFFE5484D),
        Color(0xFF221612), Color(0xFF180F0C), Color(0xFF2C1D17), Color(0xFF1C120E), Color(0xFF36241C), Color(0xFF241812), Color(0xFF4A3127),
    ),
    AppTheme(
        "rose", "Rose", true,
        Color(0xFF12080D), Color(0xFF1C0F16), Color(0xFF21121A), Color(0xFF2A1722), Color(0xFF3A2330),
        Color(0xFFFCEFF5), Color(0xFFB394A4), Color(0xFFF472B6), Color(0xFFF9A8D4), Color(0xFFF472B6), Color(0xFFDB2777),
        Color(0xFF22131B), Color(0xFF180D13), Color(0xFF2C1924), Color(0xFF1C1017), Color(0xFF36202D), Color(0xFF24141D), Color(0xFF4A2C3C),
    ),
    AppTheme(
        "graphite", "Pure black", true,
        Color(0xFF000000), Color(0xFF0B0B0B), Color(0xFF111111), Color(0xFF181818), Color(0xFF262626),
        Color(0xFFF5F5F5), Color(0xFF8F8F8F), Color(0xFFE5E5E5), Color(0xFFBDBDBD), Color(0xFF6B6B6B), Color(0xFF3A3A3A),
        Color(0xFF101010), Color(0xFF080808), Color(0xFF181818), Color(0xFF0C0C0C), Color(0xFF222222), Color(0xFF141414), Color(0xFF333333),
    ),
    AppTheme(
        "daylight", "Daylight", false,
        Color(0xFFF3F4F8), Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFE9EBF2), Color(0xFFD9DCE6),
        Color(0xFF15161C), Color(0xFF5F6272), Color(0xFF5B5BEA), Color(0xFF3B82F6), Color(0xFF7070F5), Color(0xFF4F46E5),
        Color(0xFFFFFFFF), Color(0xFFF6F7FB), Color(0xFFFFFFFF), Color(0xFFEDEFF5), Color(0xFFF7F8FC), Color(0xFFE6E8F0), Color(0xFFD0D4E0),
    ),
)

fun themeOf(key: String?): AppTheme = AppThemes.firstOrNull { it.key == key } ?: AppThemes[0]

/** The current theme's colours; every screen reads them here, so a change in Settings repaints the app at once. */
object Palette {
    var theme by mutableStateOf(AppThemes[0])
    val Background get() = theme.background
    val Panel get() = theme.panel
    val Sheet get() = theme.sheet
    val Raised get() = theme.raised
    val Line get() = theme.line
    val Text get() = theme.text
    val Muted get() = theme.muted
    val Accent get() = theme.accent
    val Accent2 get() = theme.accent2
    val Danger get() = if (theme.dark) Color(0xFFFF5B57) else Color(0xFFDC2626)
    val Good get() = if (theme.dark) Color(0xFF34D27B) else Color(0xFF16A34A)
    val Warn get() = if (theme.dark) Color(0xFFFFC542) else Color(0xFFD97706)
    val Gold get() = if (theme.dark) Color(0xFFFACC15) else Color(0xFFEAB308)

    /** A quiet top-to-bottom shade of the accent, for the few things that should stand out. */
    fun accent(): Brush = Brush.verticalGradient(listOf(theme.accentTop, theme.accentBottom))
}

/** The remote's card look, shared by every page: a soft top-to-bottom shade, a hairline edge, round corners. */
val CardShape = RoundedCornerShape(22.dp)
val CardBrush: Brush get() = Brush.verticalGradient(listOf(Palette.theme.cardTop, Palette.theme.cardBottom))

fun Modifier.card(shape: Shape = CardShape): Modifier = clip(shape).background(CardBrush).border(1.dp, Palette.Line, shape)

@Composable
fun MyTvTheme(content: @Composable () -> Unit) {
    val t = Palette.theme
    val base = if (t.dark) darkColorScheme() else lightColorScheme()
    MaterialTheme(
        colorScheme = base.copy(
            primary = t.accentBottom,
            onPrimary = Color.White,
            secondary = t.accent2,
            background = t.background,
            onBackground = t.text,
            surface = t.panel,
            onSurface = t.text,
            surfaceContainer = t.raised,
            surfaceContainerHigh = t.raised,
            surfaceContainerHighest = t.raised,
            surfaceContainerLow = t.panel,
            onSurfaceVariant = t.muted,
            outline = t.line,
            outlineVariant = t.line,
            inverseSurface = t.text,
            inverseOnSurface = t.background,
            error = Palette.Danger,
        ),
        content = content,
    )
}

/** The app's mark: the launcher icon's TV glyph on its indigo-to-cyan gradient. */
@Composable
fun Logo(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier.size(size).clip(RoundedCornerShape(size * 0.28f)).background(Palette.accent()),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ic_tile), null, Modifier.size(size * 0.64f), tint = Color.White)
    }
}

package com.rork.pinevalleychurch.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * The six selectable Pine Valley color palettes — values mirror the iOS app exactly.
 */
enum class ThemePalette(
    val key: String,
    val label: String,
    val pine: Color,
    val pineLight: Color,
    val pineMuted: Color,
    val gold: Color,
    val earthBrown: Color,
    val deepTeal: Color,
    val sandstone: Color
) {
    FOREST(
        key = "forest", label = "Forest",
        pine = Color(0xFF1F4733), pineLight = Color(0xFF2E6B4F), pineMuted = Color(0xFF408061),
        gold = Color(0xFFD1B070), earthBrown = Color(0xFF8C6B52), deepTeal = Color(0xFF245C61),
        sandstone = Color(0xFFD9C7AD)
    ),
    OCEAN(
        key = "ocean", label = "Ocean",
        pine = Color(0xFF14385C), pineLight = Color(0xFF24669E), pineMuted = Color(0xFF4D8CB8),
        gold = Color(0xFFEBBD5C), earthBrown = Color(0xFF6B6675), deepTeal = Color(0xFF1A5775),
        sandstone = Color(0xFFD1DBE6)
    ),
    SUNSET(
        key = "sunset", label = "Sunset",
        pine = Color(0xFF6B2924), pineLight = Color(0xFFDB6633), pineMuted = Color(0xFFEB8F5C),
        gold = Color(0xFFF5C752), earthBrown = Color(0xFF8F573D), deepTeal = Color(0xFF52333D),
        sandstone = Color(0xFFF5DBB8)
    ),
    ROYAL(
        key = "royal", label = "Royal",
        pine = Color(0xFF33246B), pineLight = Color(0xFF5C47B3), pineMuted = Color(0xFF8570D1),
        gold = Color(0xFFEBBD66), earthBrown = Color(0xFF665780), deepTeal = Color(0xFF2E3375),
        sandstone = Color(0xFFDBD1F0)
    ),
    SLATE(
        key = "slate", label = "Slate",
        pine = Color(0xFF2E3842), pineLight = Color(0xFF52667A), pineMuted = Color(0xFF758A99),
        gold = Color(0xFFC7A86B), earthBrown = Color(0xFF6B6B75), deepTeal = Color(0xFF384D5C),
        sandstone = Color(0xFFD6DBE0)
    ),
    ROSE(
        key = "rose", label = "Rose",
        pine = Color(0xFF612447), pineLight = Color(0xFFC7477A), pineMuted = Color(0xFFE0759E),
        gold = Color(0xFFF5B875), earthBrown = Color(0xFF805266), deepTeal = Color(0xFF572E4D),
        sandstone = Color(0xFFF5D6E0)
    );

    companion object {
        val warmCream: Color = Color(0xFFF7F2E8)

        fun fromKey(key: String?): ThemePalette =
            entries.firstOrNull { it.key == key } ?: FOREST
    }
}

enum class AppearanceMode(val key: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromKey(key: String?): AppearanceMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

/**
 * Global theme state, persisted in SharedPreferences and observed by Compose.
 */
object ThemeController {
    private const val PREFS_NAME = "pvc_prefs"
    private const val KEY_PALETTE = "themePalette"
    private const val KEY_MODE = "appearanceMode"

    var palette: ThemePalette by mutableStateOf(ThemePalette.FOREST)
        private set

    var appearanceMode: AppearanceMode by mutableStateOf(AppearanceMode.SYSTEM)
        private set

    fun init(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        palette = ThemePalette.fromKey(prefs.getString(KEY_PALETTE, null))
        appearanceMode = AppearanceMode.fromKey(prefs.getString(KEY_MODE, null))
    }

    fun setPalette(context: Context, newPalette: ThemePalette) {
        palette = newPalette
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_PALETTE, newPalette.key).apply()
    }

    fun setAppearanceMode(context: Context, mode: AppearanceMode) {
        appearanceMode = mode
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_MODE, mode.key).apply()
    }
}

/** Bottom black gradient used over hero images, mirrors the iOS Theme.heroGradient. */
val heroGradient: Brush = Brush.verticalGradient(
    0.3f to Color.Transparent,
    1.0f to Color.Black.copy(alpha = 0.85f)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val palette = ThemeController.palette
    val darkTheme = when (ThemeController.appearanceMode) {
        AppearanceMode.SYSTEM -> isSystemInDarkTheme()
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.pineLight,
            onPrimary = Color.White,
            secondary = palette.gold,
            tertiary = palette.deepTeal,
            background = Color(0xFF000000),
            onBackground = Color(0xFFF2F2F7),
            surface = Color(0xFF000000),
            onSurface = Color(0xFFF2F2F7),
            surfaceVariant = Color(0xFF1C1C1E),
            onSurfaceVariant = Color(0xFFAEAEB2),
            surfaceContainerHigh = Color(0xFF2C2C2E),
            surfaceContainerLow = Color(0xFF1C1C1E),
            outline = Color(0xFF48484A)
        )
    } else {
        lightColorScheme(
            primary = palette.pineLight,
            onPrimary = Color.White,
            secondary = palette.gold,
            tertiary = palette.deepTeal,
            background = Color(0xFFFFFFFF),
            onBackground = Color(0xFF1C1C1E),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF1C1C1E),
            surfaceVariant = Color(0xFFF2F2F7),
            onSurfaceVariant = Color(0xFF6C6C70),
            surfaceContainerHigh = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF2F2F7),
            outline = Color(0xFFC6C6C8)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}

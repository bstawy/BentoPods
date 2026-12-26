package eu.darken.capod.main.ui.widget

import android.graphics.Color
import android.os.Bundle
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import kotlinx.serialization.Serializable

@Serializable
data class WidgetTheme(
    @ColorInt val backgroundColor: Int? = null,
    @ColorInt val foregroundColor: Int? = null,
    val backgroundAlpha: Int = 255,
    val showDeviceLabel: Boolean = true,
) {

    enum class Preset(
        @ColorInt val presetBg: Int?,
        @ColorInt val presetFg: Int?,
    ) {
        // Carefold palette (mockups v4). MATERIAL_YOU is the default: resolved
        // colors are Carefold light/dark following the system night mode at
        // render time (see WidgetRenderStateMapper).
        MATERIAL_YOU(null, null),
        CLASSIC_DARK(0xFF1E2A22.toInt(), 0xFFF5F5F7.toInt()), // Carefold.DarkCard
        CLASSIC_LIGHT(0xFFFFFFFF.toInt(), 0xFF14201A.toInt()), // white / Carefold.Ink
        BLUE(0xFF8B9CF9.toInt(), 0xFFFFFFFF.toInt()), // Carefold.Periwinkle
        GREEN(0xFFC8F542.toInt(), 0xFF14201A.toInt()), // Carefold.Lime / Ink
        RED(0xFFFF3B30.toInt(), 0xFFFFFFFF.toInt()),
    }

    companion object {
        private const val KEY_THEME_MODE = "capod_theme_mode"
        private const val KEY_CUSTOM_BG = "capod_custom_bg"
        private const val KEY_CUSTOM_FG = "capod_custom_fg"
        private const val KEY_BG_ALPHA = "capod_bg_alpha"
        private const val KEY_SHOW_LABEL = "capod_show_label"

        private const val MODE_MATERIAL_YOU = "material_you"
        private const val MODE_CUSTOM = "custom"

        val DEFAULT = WidgetTheme()

        /**
         * Reads a [WidgetTheme] from the legacy `AppWidgetManager.getAppWidgetOptions()` Bundle.
         * Returns `null` if the Bundle holds none of the legacy keys — distinguishing "system reset
         * the Bundle to system-only keys" from "user picked Material You + 255".
         */
        fun fromLegacyBundleOrNull(bundle: Bundle): WidgetTheme? {
            val hasLegacyKey = bundle.containsKey(KEY_THEME_MODE)
                    || bundle.containsKey(KEY_BG_ALPHA)
                    || bundle.containsKey(KEY_SHOW_LABEL)
                    || bundle.containsKey(KEY_CUSTOM_BG)
                    || bundle.containsKey(KEY_CUSTOM_FG)
            if (!hasLegacyKey) return null
            val mode = bundle.getString(KEY_THEME_MODE, MODE_MATERIAL_YOU)
            val showLabel = bundle.getBoolean(KEY_SHOW_LABEL, true)
            val alpha = bundle.getInt(KEY_BG_ALPHA, 255).coerceIn(0, 255)
            return if (mode == MODE_CUSTOM) {
                WidgetTheme(
                    backgroundColor = if (bundle.containsKey(KEY_CUSTOM_BG)) bundle.getInt(KEY_CUSTOM_BG) else null,
                    foregroundColor = if (bundle.containsKey(KEY_CUSTOM_FG)) bundle.getInt(KEY_CUSTOM_FG) else null,
                    backgroundAlpha = alpha,
                    showDeviceLabel = showLabel,
                )
            } else {
                WidgetTheme(
                    backgroundAlpha = alpha,
                    showDeviceLabel = showLabel,
                )
            }
        }

        fun applyAlpha(@ColorInt color: Int, alpha: Int): Int {
            val clampedAlpha = alpha.coerceIn(0, 255)
            return Color.argb(clampedAlpha, Color.red(color), Color.green(color), Color.blue(color))
        }

        fun bestContrastForeground(@ColorInt bgColor: Int): Int {
            val whiteContrast = ColorUtils.calculateContrast(Color.WHITE, bgColor)
            val blackContrast = ColorUtils.calculateContrast(Color.BLACK, bgColor)
            return if (whiteContrast >= blackContrast) Color.WHITE else Color.BLACK
        }

        fun matchPreset(theme: WidgetTheme): Preset? = Preset.entries.firstOrNull { preset ->
            preset.presetBg == theme.backgroundColor && preset.presetFg == theme.foregroundColor
        } ?: LEGACY_PRESETS.firstOrNull { (_, bg, fg) ->
            // Widgets configured with the pre-BentoPods preset colors keep
            // rendering their stored colors; only the selected chip is mapped.
            bg == theme.backgroundColor && fg == theme.foregroundColor
        }?.first

        private val LEGACY_PRESETS = listOf(
            Triple(Preset.CLASSIC_DARK, 0xFF1E1E1E.toInt(), 0xFFFFFFFF.toInt()),
            Triple(Preset.CLASSIC_LIGHT, 0xFFFFFFFF.toInt(), 0xFF1E1E1E.toInt()),
            Triple(Preset.BLUE, 0xFF1565C0.toInt(), 0xFFFFFFFF.toInt()),
            Triple(Preset.GREEN, 0xFF2E7D32.toInt(), 0xFFFFFFFF.toInt()),
            Triple(Preset.RED, 0xFFC62828.toInt(), 0xFFFFFFFF.toInt()),
            // Pre-Carefold Apple-palette presets: stored colors keep rendering,
            // only the selected chip in the config screen is mapped.
            Triple(Preset.CLASSIC_DARK, 0xFF1C1C1E.toInt(), 0xFFF5F5F7.toInt()),
            Triple(Preset.CLASSIC_LIGHT, 0xFFFFFFFF.toInt(), 0xFF1D1D1F.toInt()),
            Triple(Preset.BLUE, 0xFF0071E3.toInt(), 0xFFFFFFFF.toInt()),
            Triple(Preset.GREEN, 0xFF248A3D.toInt(), 0xFFFFFFFF.toInt()),
        )
    }

}

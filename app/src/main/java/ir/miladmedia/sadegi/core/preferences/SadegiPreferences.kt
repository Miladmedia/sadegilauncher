package ir.miladmedia.sadegi.core.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import ir.miladmedia.sadegi.ui.components.AppIconStyle
import ir.miladmedia.sadegi.ui.theme.SadegiFontChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "sadegi_prefs")

data class SadegiSettingsState(
    val isRtl: Boolean = true,
    val fontChoice: SadegiFontChoice = SadegiFontChoice.VAZIRMATN,
    val fontScale: Float = 1.0f,
    val lineHeightMultiplier: Float = 1.35f,
    val widgetScale: Float = 1.0f,
    val iconStyle: AppIconStyle = AppIconStyle.FRAMED_CIRCLE,
    val usePureBlackBackground: Boolean = false,
    val showAnalogClock: Boolean = true,
    val isUltraPowerSaving: Boolean = false,
    val essentialPackages: Set<String> = emptySet()
)

class SadegiPreferences(private val context: Context) {

    private object Keys {
        val IS_RTL = booleanPreferencesKey("is_rtl")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LINE_HEIGHT = floatPreferencesKey("line_height")
        val WIDGET_SCALE = floatPreferencesKey("widget_scale")
        val ICON_STYLE = stringPreferencesKey("icon_style")
        val PURE_BLACK_BG = booleanPreferencesKey("pure_black_bg")
        val SHOW_ANALOG = booleanPreferencesKey("show_analog")
        val ULTRA_POWER = booleanPreferencesKey("ultra_power")
        val ESSENTIAL_APPS = stringSetPreferencesKey("essential_apps")
    }

    val settingsFlow: Flow<SadegiSettingsState> = context.dataStore.data.map { prefs ->
        SadegiSettingsState(
            isRtl = prefs[Keys.IS_RTL] ?: true,
            fontChoice = prefs[Keys.FONT_CHOICE]?.let {
                runCatching { SadegiFontChoice.valueOf(it) }.getOrNull()
            } ?: SadegiFontChoice.VAZIRMATN,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            lineHeightMultiplier = prefs[Keys.LINE_HEIGHT] ?: 1.35f,
            widgetScale = prefs[Keys.WIDGET_SCALE] ?: 1.0f,
            iconStyle = prefs[Keys.ICON_STYLE]?.let {
                runCatching { AppIconStyle.valueOf(it) }.getOrNull()
            } ?: AppIconStyle.FRAMED_CIRCLE,
            usePureBlackBackground = prefs[Keys.PURE_BLACK_BG] ?: false,
            showAnalogClock = prefs[Keys.SHOW_ANALOG] ?: true,
            isUltraPowerSaving = prefs[Keys.ULTRA_POWER] ?: false,
            essentialPackages = prefs[Keys.ESSENTIAL_APPS] ?: emptySet()
        )
    }

    suspend fun setUltraPowerSaving(enabled: Boolean) {
        context.dataStore.edit { it[Keys.ULTRA_POWER] = enabled }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    }

    suspend fun setWidgetScale(scale: Float) {
        context.dataStore.edit { it[Keys.WIDGET_SCALE] = scale }
    }

    suspend fun setIconStyle(style: AppIconStyle) {
        context.dataStore.edit { it[Keys.ICON_STYLE] = style.name }
    }

    suspend fun setPureBlackBackground(pureBlack: Boolean) {
        context.dataStore.edit { it[Keys.PURE_BLACK_BG] = pureBlack }
    }

    suspend fun setEssentialPackages(packages: Set<String>) {
        context.dataStore.edit { it[Keys.ESSENTIAL_APPS] = packages }
    }
}

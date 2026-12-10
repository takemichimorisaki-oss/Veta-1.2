package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AudioToolPreferences
import com.example.data.model.BackgroundStyle
import com.example.data.model.CustomThemeSpec
import com.example.data.model.DiscStyle
import com.example.data.model.EqPreset
import com.example.data.model.HomeModuleType
import com.example.data.model.LgbtFlag
import com.example.data.model.ThemeAccent
import com.example.data.model.ThemePreferences
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "josh_music_prefs")

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val ACCENT = stringPreferencesKey("theme_accent")
        val BACKGROUND_STYLE = stringPreferencesKey("background_style")
        val CUSTOM_BG_URI = stringPreferencesKey("custom_bg_uri")
        val DISC_STYLE = stringPreferencesKey("disc_style")
        val LGBT_FLAG = stringPreferencesKey("lgbt_flag")
        val CUSTOM_THEME_DATA = stringPreferencesKey("custom_theme_data")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS = stringPreferencesKey("eq_bands")
        val VOLUME_BOOST_MB = intPreferencesKey("volume_boost_mb")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_STATUS = stringPreferencesKey("profile_status")
        val PROFILE_AVATAR = stringPreferencesKey("profile_avatar")
        val JAMENDO_CLIENT_ID = stringPreferencesKey("jamendo_client_id")
        val HOME_MODULES_ORDER = stringPreferencesKey("home_modules_order")
        val BG_BLUR_DP = floatPreferencesKey("bg_blur_dp")
        val BG_DIM_ALPHA = floatPreferencesKey("bg_dim_alpha")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    }

    val themePreferences: Flow<ThemePreferences> = context.dataStore.data.map { prefs ->
        val accent = prefs[Keys.ACCENT]?.let { runCatching { ThemeAccent.valueOf(it) }.getOrNull() }
            ?: ThemeAccent.MLM_PRIDE
        val bgStyle = prefs[Keys.BACKGROUND_STYLE]?.let { runCatching { BackgroundStyle.valueOf(it) }.getOrNull() }
            ?: BackgroundStyle.PRIDE_AURORA
        val discStyle = prefs[Keys.DISC_STYLE]?.let { runCatching { DiscStyle.valueOf(it) }.getOrNull() }
            ?: DiscStyle.VINYL
        val lgbtFlag = prefs[Keys.LGBT_FLAG]?.let { runCatching { LgbtFlag.valueOf(it) }.getOrNull() }
            ?: LgbtFlag.MLM_PRIDE
        val customTheme = prefs[Keys.CUSTOM_THEME_DATA]?.let(::decodeCustomTheme)

        ThemePreferences(
            accent = accent,
            backgroundStyle = bgStyle,
            customBackgroundUri = prefs[Keys.CUSTOM_BG_URI],
            discStyle = discStyle,
            lgbtFlag = lgbtFlag,
            customTheme = customTheme,
            backgroundBlurDp = (prefs[Keys.BG_BLUR_DP] ?: 24f).coerceIn(0f, 48f),
            backgroundDimAlpha = (prefs[Keys.BG_DIM_ALPHA] ?: 0.58f).coerceIn(0.15f, 0.92f),
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: false,
        )
    }

    val audioToolPreferences: Flow<AudioToolPreferences> = context.dataStore.data.map { prefs ->
        val eqEnabled = prefs[Keys.EQ_ENABLED] ?: true
        val preset = prefs[Keys.EQ_PRESET]?.let { runCatching { EqPreset.valueOf(it) }.getOrNull() }
            ?: EqPreset.NORMAL
        val customBands = prefs[Keys.EQ_BANDS]
            ?.split(",")
            ?.mapNotNull { it.toIntOrNull() }
            ?.takeIf { it.size == 5 }
            ?: listOf(0, 0, 0, 0, 0)
        val boost = (prefs[Keys.VOLUME_BOOST_MB] ?: 0).coerceIn(0, 1000)
        AudioToolPreferences(
            eqEnabled = eqEnabled,
            eqPreset = preset,
            customBandLevels = customBands,
            volumeBoostMb = boost,
        )
    }

    val userProfile: Flow<UserProfile> = context.dataStore.data.map { prefs ->
        UserProfile(
            name = prefs[Keys.PROFILE_NAME] ?: "Josh",
            status = prefs[Keys.PROFILE_STATUS] ?: "Disfruta la música",
            avatarUri = prefs[Keys.PROFILE_AVATAR],
        )
    }

    val jamendoClientId: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.JAMENDO_CLIENT_ID] ?: ""
    }

    val homeModulesOrder: Flow<List<HomeModuleType>> = context.dataStore.data.map { prefs ->
        val saved = prefs[Keys.HOME_MODULES_ORDER]
            ?.split(",")
            ?.mapNotNull { name -> runCatching { HomeModuleType.valueOf(name) }.getOrNull() }
            ?.distinct()
            .orEmpty()
        val missing = HomeModuleType.entries.filterNot { it in saved }
        saved + missing
    }

    suspend fun setThemeAccent(accent: ThemeAccent) {
        context.dataStore.edit {
            it[Keys.ACCENT] = accent.name
            it.remove(Keys.CUSTOM_THEME_DATA)
            if (it[Keys.BACKGROUND_STYLE] == BackgroundStyle.SOLID_CUSTOM.name) {
                it[Keys.BACKGROUND_STYLE] = BackgroundStyle.PRIDE_AURORA.name
            }
        }
    }

    suspend fun setCustomTheme(spec: CustomThemeSpec) {
        context.dataStore.edit {
            it[Keys.CUSTOM_THEME_DATA] = encodeCustomTheme(spec)
            it[Keys.BACKGROUND_STYLE] = BackgroundStyle.SOLID_CUSTOM.name
        }
    }

    suspend fun restoreDefaultTheme() {
        context.dataStore.edit {
            it[Keys.ACCENT] = ThemeAccent.MLM_PRIDE.name
            it[Keys.BACKGROUND_STYLE] = BackgroundStyle.PRIDE_AURORA.name
            it.remove(Keys.CUSTOM_THEME_DATA)
            it.remove(Keys.CUSTOM_BG_URI)
            it[Keys.BG_BLUR_DP] = 24f
            it[Keys.BG_DIM_ALPHA] = 0.58f
        }
    }

    suspend fun setBackgroundStyle(style: BackgroundStyle) {
        context.dataStore.edit { it[Keys.BACKGROUND_STYLE] = style.name }
    }

    suspend fun setCustomBackgroundUri(uri: String?) {
        context.dataStore.edit {
            if (uri == null) it.remove(Keys.CUSTOM_BG_URI) else it[Keys.CUSTOM_BG_URI] = uri
            it[Keys.BACKGROUND_STYLE] = BackgroundStyle.CUSTOM_IMAGE.name
        }
    }

    suspend fun setBackgroundBlurDp(blurDp: Float) {
        context.dataStore.edit { it[Keys.BG_BLUR_DP] = blurDp.coerceIn(0f, 48f) }
    }

    suspend fun setBackgroundDimAlpha(alpha: Float) {
        context.dataStore.edit { it[Keys.BG_DIM_ALPHA] = alpha.coerceIn(0.15f, 0.92f) }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    suspend fun setDiscStyle(style: DiscStyle) {
        context.dataStore.edit { it[Keys.DISC_STYLE] = style.name }
    }

    suspend fun setLgbtFlag(flag: LgbtFlag) {
        context.dataStore.edit { it[Keys.LGBT_FLAG] = flag.name }
    }

    suspend fun setEqEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.EQ_ENABLED] = enabled }
    }

    suspend fun setEqPreset(preset: EqPreset) {
        context.dataStore.edit {
            it[Keys.EQ_PRESET] = preset.name
            if (preset != EqPreset.CUSTOM) {
                it[Keys.EQ_BANDS] = preset.bandLevelsMb.joinToString(",")
            }
        }
    }

    suspend fun setCustomEqBands(levels: List<Int>) {
        context.dataStore.edit {
            it[Keys.EQ_PRESET] = EqPreset.CUSTOM.name
            it[Keys.EQ_BANDS] = levels.take(5).joinToString(",")
        }
    }

    suspend fun setVolumeBoostMb(boostMb: Int) {
        context.dataStore.edit { it[Keys.VOLUME_BOOST_MB] = boostMb.coerceIn(0, 1000) }
    }

    suspend fun updateProfile(name: String, status: String, avatarUri: String?) {
        context.dataStore.edit {
            it[Keys.PROFILE_NAME] = name.ifBlank { "Josh" }
            it[Keys.PROFILE_STATUS] = status.ifBlank { "Disfruta la música" }
            if (avatarUri == null) it.remove(Keys.PROFILE_AVATAR) else it[Keys.PROFILE_AVATAR] = avatarUri
        }
    }

    suspend fun setJamendoClientId(clientId: String) {
        context.dataStore.edit { it[Keys.JAMENDO_CLIENT_ID] = clientId.trim() }
    }

    suspend fun setHomeModulesOrder(order: List<HomeModuleType>) {
        context.dataStore.edit {
            it[Keys.HOME_MODULES_ORDER] = order.joinToString(",") { item -> item.name }
        }
    }

    private fun encodeCustomTheme(spec: CustomThemeSpec): String {
        return listOf(
            spec.backgroundHex,
            spec.textHex,
            spec.buttonHex,
            spec.iconHex,
            spec.barHex,
            spec.cardHex,
            spec.progressHex,
        ).joinToString(",")
    }

    private fun decodeCustomTheme(raw: String): CustomThemeSpec? {
        val parts = raw.split(",").mapNotNull { it.toLongOrNull() }
        if (parts.size != 7) return null
        return CustomThemeSpec(
            backgroundHex = parts[0],
            textHex = parts[1],
            buttonHex = parts[2],
            iconHex = parts[3],
            barHex = parts[4],
            cardHex = parts[5],
            progressHex = parts[6],
        )
    }
}

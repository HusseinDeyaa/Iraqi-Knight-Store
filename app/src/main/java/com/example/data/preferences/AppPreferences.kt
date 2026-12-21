package com.example.data.preferences

import android.content.Context
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("iraqi_knight_prefs", Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(
        ThemeMode.fromKey(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.key))
    )
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    private val _readerFontScale = MutableStateFlow(
        prefs.getFloat(KEY_READER_FONT_SCALE, 1.0f).coerceIn(0.85f, 1.45f)
    )
    val readerFontScale: StateFlow<Float> = _readerFontScale.asStateFlow()

    private val _blogTitle = MutableStateFlow(
        prefs.getString(KEY_BLOG_TITLE, "الفارس العراقي") ?: "الفارس العراقي"
    )
    val blogTitle: StateFlow<String> = _blogTitle.asStateFlow()

    private val _blogSubtitle = MutableStateFlow(
        prefs.getString(KEY_BLOG_SUBTITLE, "متجر ومدونة الفارس العراقي")
            ?: "متجر ومدونة الفارس العراقي"
    )
    val blogSubtitle: StateFlow<String> = _blogSubtitle.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.key).apply()
    }

    fun setReaderFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.45f)
        _readerFontScale.value = clamped
        prefs.edit().putFloat(KEY_READER_FONT_SCALE, clamped).apply()
    }

    fun saveBlogMeta(title: String, subtitle: String) {
        if (title.isNotBlank()) {
            _blogTitle.value = title
            prefs.edit().putString(KEY_BLOG_TITLE, title).apply()
        }
        if (subtitle.isNotBlank()) {
            _blogSubtitle.value = subtitle
            prefs.edit().putString(KEY_BLOG_SUBTITLE, subtitle).apply()
        }
    }

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_READER_FONT_SCALE = "reader_font_scale"
        const val KEY_BLOG_TITLE = "blog_title"
        const val KEY_BLOG_SUBTITLE = "blog_subtitle"
    }
}

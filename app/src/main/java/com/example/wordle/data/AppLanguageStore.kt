package com.example.wordle.data

import android.content.Context
import android.content.res.Configuration
import com.example.wordle.model.GameLanguage
import java.util.Locale

// Uygulama yazılarının dilini saklar. Seçim yapılmadıysa telefonun dili geçerlidir.
object AppLanguageStore {

    private const val FILE_NAME = "app_language"
    private const val KEY_LANGUAGE = "language"

    fun save(context: Context, language: GameLanguage) {
        preferences(context).edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    // Ekran oluşurken çağrılır, yazıları seçilen dilden yükleyen bir context döner
    fun wrap(context: Context): Context {
        val savedName = preferences(context).getString(KEY_LANGUAGE, null)
        val language = GameLanguage.entries.firstOrNull { it.name == savedName } ?: return context
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(language.localeTag))
        return context.createConfigurationContext(configuration)
    }

    // Ekranda şu an hangi dil görünüyor
    fun current(context: Context): GameLanguage {
        val locale = context.resources.configuration.locales[0]
        return if (locale.language == "tr") GameLanguage.TURKISH else GameLanguage.ENGLISH
    }

    private fun preferences(context: Context) =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)
}

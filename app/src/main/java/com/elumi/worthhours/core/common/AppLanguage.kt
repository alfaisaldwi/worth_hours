package com.elumi.worthhours.core.common

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

object AppLanguage {
    const val SYSTEM = ""
    const val INDONESIAN = "id"
    const val ENGLISH = "en"

    private const val PREFS = "worthittho"
    private const val KEY = "app_language"

    fun selected(context: Context): String =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java)
                .applicationLocales.get(0)?.language.orEmpty()
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(KEY, SYSTEM).orEmpty()
        }

    fun apply(activity: Activity, code: String) {
        require(code == SYSTEM || code == INDONESIAN || code == ENGLISH)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                if (code == SYSTEM) LocaleList.getEmptyLocaleList()
                else LocaleList.forLanguageTags(code)
        } else {
            activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, code).apply()
            activity.recreate()
        }
    }

    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) return base
        val code = selected(base)
        val locale = if (code == SYSTEM) {
            base.resources.configuration.locales[0]
        } else {
            Locale.forLanguageTag(code)
        }
        Locale.setDefault(locale)
        if (code == SYSTEM) return base
        val config = Configuration(base.resources.configuration).apply {
            setLocale(locale)
            setLayoutDirection(locale)
        }
        return base.createConfigurationContext(config)
    }
}

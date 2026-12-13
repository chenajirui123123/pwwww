package com.wardrobe.atelier.data

import android.content.Context
import android.app.LocaleManager
import android.os.Build
import android.os.LocaleList
import com.wardrobe.atelier.domain.LanguageSettings
import org.json.JSONObject

class LocalLanguageSettings(context: Context) : LanguageSettings {
    private val context = context.applicationContext
    private val preferences = this.context.getSharedPreferences("appearance", Context.MODE_PRIVATE)
    override fun isEnglish(): Boolean = preferences.getBoolean("english", false)
    override fun saveEnglish(english: Boolean) {
        preferences.edit().putBoolean("english", english).apply()
        if (Build.VERSION.SDK_INT >= 33) {
            val manager = context.getSystemService(LocaleManager::class.java)
            val locales = LocaleList.forLanguageTags(if (english) "en" else "zh-CN")
            if (manager.applicationLocales != locales) manager.applicationLocales = locales
        }
    }
    override fun translations(): Map<String, String> {
        val json = JSONObject(context.assets.open("english.json").bufferedReader().use { it.readText() })
        return json.keys().asSequence().associateWith { json.getString(it) }
    }
}

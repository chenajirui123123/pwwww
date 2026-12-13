package com.wardrobe.atelier.presentation

import androidx.compose.runtime.*
import com.wardrobe.atelier.domain.LanguageSettings

/** UI language only: persisted domain keys and user-entered content are never rewritten. */
object LanguagePreferences {
    var english by mutableStateOf(false)
        private set
    private var initialized = false
    private lateinit var settings: LanguageSettings
    private var translations = emptyMap<String, String>()

    fun initialize(settings: LanguageSettings) {
        if (initialized) return
        this.settings = settings
        translations = settings.translations()
        english = settings.isEnglish()
        initialized = true
    }

    fun select(useEnglish: Boolean) {
        settings.saveEnglish(useEnglish)
        english = useEnglish
    }

    fun text(value: String): String {
        if (!english) return value
        translations[value]?.let { return it }
        EnglishTemplates.translate(value, ::text)?.let { return it }
        // Composite labels are UI-owned; unknown parts (including user content) stay verbatim.
        for (separator in listOf(" · ", " / ", " → ")) {
            if (separator in value) return value.split(separator).joinToString(separator) { text(it) }
        }
        return value
    }
}


/** Anchored templates keep dynamic values separate from translated interface copy. */
internal object EnglishTemplates {
    private val rules = listOf(
        "衣橱里已有 (\\d+) 件同类别衣物" to "$1 items in this category already owned",
        "衣橱里已有 (\\d+) 件同色同类别衣物" to "$1 items in this category and color already owned",
        "(\\d+) 件单品" to "$1 pieces",
        "已选 (\\d+) 件" to "$1 selected",
        "已拥有 (\\d+) 件" to "$1 items owned",
        "(\\d+) 件衣物，记在这里就好。" to "$1 items, remembered here.",
        "继续加照片（(\\d+)/20）" to "Add photos ($1/20)",
        "第 (\\d+) 件" to "Item $1",
        "第 (\\d+) 件名字（可不填）" to "Item $1 name (optional)",
        "保存这 (\\d+) 件衣物" to "Save $1 items",
        "已记下 (\\d+) 件衣物" to "$1 items saved",
        "\\+(\\d+) 件 · 见单品列表" to "+$1 items · See list",
        "锁定 (\\d+) 件 · 本轮跳过 (\\d+) 件" to "$1 locked · $2 excluded",
        "(\\d+) 件 · (\\d+) 套 · 已装 (\\d+)/(\\d+)" to "$1 items · $2 outfits · $3/$4 packed",
        "(\\d+) 套" to "$1 outfits",
        "(\\d+) 件" to "$1 items",
        "组合 (\\d+)" to "Outfit $1",
        "(\\d+)次" to "$1 times",
        "(\\d+)天" to "$1 days",
        "(\\d+) 天无记录" to "$1 days without records",
        "(\\d+) 件衣物（含归档）" to "$1 items (including archived)",
        "(\\d+) 月" to "Month $1",
        "(\\d+) 月 (\\d+) 日" to "$1/$2",
        "(\\d+) 件单品 · 计划" to "$1 pieces · Planned",
        "(\\d+) 件有待处理的手动标记" to "$1 manually flagged items",
        "本次找到 (\\d+) 套不同穿搭；可以增加携带件数，或放宽季节。" to "$1 different outfits found. Increase the packing limit or broaden the season.",
        "用 (\\d+) 件衣物组成 (\\d+) 套穿搭。" to "$2 outfits using $1 pieces."
    ).map { (pattern, replacement) -> Regex("^$pattern$") to replacement }
    private val careCount = Regex("(可穿|待洗|清洗中) ([0-9]+)")
    private val imageError = Regex("第 ([0-9]+) 张图片：(.*)")
    fun translate(value: String, part: (String) -> String = { it }): String? {
        careCount.matchEntire(value)?.destructured?.let { (state, n) -> return "${part(state)} ($n)" }
        imageError.matchEntire(value)?.destructured?.let { (n, error) -> return "Image $n: ${part(error)}" }
        if (value.startsWith("按") && value.endsWith("筛选"))
            return "Season: " + part(value.removePrefix("按").removeSuffix("筛选"))
        if (value.startsWith("偏向") && value.endsWith("款式"))
            return "Style: " + part(value.removePrefix("偏向").removeSuffix("款式"))
        if (value.endsWith("列表为空")) return "No items: " + part(value.removeSuffix("列表为空"))
        if (value.endsWith("有穿着记录的衣物"))
            return "Items with wear records: " + part(value.removeSuffix("有穿着记录的衣物"))
        if (value.startsWith("没有超过 ") && value.endsWith(" 未更新穿着记录的衣物。"))
            return "No items without a wear record for over " + part(value.removePrefix("没有超过 ").removeSuffix(" 未更新穿着记录的衣物。")) + "."
        for ((pattern, replacement) in rules) {
            if (pattern.matches(value)) return pattern.replace(value, replacement)
        }
        return null
    }
}

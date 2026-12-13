package com.wardrobe.atelier.ui

import com.wardrobe.atelier.presentation.LanguagePreferences
import com.wardrobe.atelier.domain.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

fun localized(value: String): String = LanguagePreferences.text(value)

private val storageDefaults = setOf("衣柜", "鞋架", "收纳箱", "待放置")
fun storageLabel(value: String) = if (value in storageDefaults) localized(value) else value

private val garmentTerms = (Categories + Silhouettes.values.flatten()).toSet()
private val numberedGarment = Regex("(.+) ([0-9]+)")
private val generatedOutfit = Regex("(日常|通勤|休闲|运动)灵感 ([0-9]+)")

private fun systemGarmentName(value: String): String {
    val direct = localized(value)
    if (!LanguagePreferences.english || direct != value) return direct
    numberedGarment.matchEntire(value)?.destructured?.let { (category, index) ->
        if (category in Categories) return "${localized(category)} $index"
    }
    for (color in PaletteNames) {
        val piece = value.removePrefix(color)
        if (piece != value && piece in garmentTerms) return "${localized(color)} ${localized(piece).lowercase()}"
    }
    return value
}

private fun outfitTitle(value: String): String {
    if (LanguagePreferences.english) generatedOutfit.matchEntire(value)?.destructured?.let { (mood, index) ->
        return "${localized(mood)} outfit $index"
    }
    return localized(value)
}

val Garment.displayName get() = if (systemName) systemGarmentName(name) else name
val Outfit.displayName get() = if (systemName) outfitTitle(name) else name
val Outfit.displayNotes get() = if (systemNotes) localized(notes) else notes
val Plan.displayTitle get() = if (systemTitle) outfitTitle(title) else title
val Wear.displayNotes get() = if (systemNotes) localized(notes) else notes
val Capsule.displayName get() = if (systemName) localized(name) else name
val Account.displayNickname get() = if (systemNickname) localized(nickname) else nickname

/** English tags supplement, rather than replace, literal name/location search. */
fun matchesLocalized(g: Garment, query: String): Boolean {
    if (WardrobeSearch.matches(g, query)) return true
    val searchable = listOf(g.name, g.displayName, g.brand, g.location, storageLabel(g.location), g.notes, localized(g.category), localized(g.style), localized(g.color), localized(g.season)).joinToString(" ").lowercase()
    return query.trim().lowercase().split(Regex("[\\s,/]+"))
        .filter { it.isNotBlank() }.all { searchable.contains(it) }
}

@Composable
fun LanguageSelector() {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(localized("语言"))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilterChip(colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink, selectedLabelColor = Teal), selected = !LanguagePreferences.english,
                onClick = { LanguagePreferences.select(false) }, label = { Text(localized("简体中文")) })
            FilterChip(colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink, selectedLabelColor = Teal), selected = LanguagePreferences.english,
                onClick = { LanguagePreferences.select(true) }, label = { Text("English") })
        }
    }
}

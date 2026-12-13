package com.wardrobe.atelier.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wardrobe.atelier.R
import com.wardrobe.atelier.domain.*
import com.wardrobe.atelier.presentation.*

internal val TravelBlue = Color(0xFF285E92)

@Composable
internal fun CalendarTrips(data: Wardrobe, date: String, onBack: () -> Unit, navigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        DetailTop("旅行日程", onBack)
        LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (data.trips.isEmpty()) item {
                EditorialBanner("还没有旅行日程", "选好日期，再决定带哪些衣物。", R.drawable.capsule_stage)
            }
            item { ActionButton("添加旅行", { navigate("trip/0/$date") }, Modifier.fillMaxWidth(), icon = "plus") }
            items(data.trips, key = { "trip/${it.id}" }) { trip ->
                val capsule = data.capsules.find { it.id == trip.capsuleId } ?: return@items
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProfileRow("calendar", trip.name.ifBlank { capsule.displayName }, "${trip.start} — ${trip.end}",
                        Modifier.weight(1f), translate = false) { navigate("day/${trip.start}") }
                    IconTap("edit", "调整行程", { navigate("trip/${trip.id}/$date") })
                }
            }
            item { SectionTitle("我的旅行胶囊") }
            items(data.capsules, key = { "capsule/${it.id}" }) { c ->
                ProfileRow("suitcase", c.displayName, localized("${c.items.size} 件单品"), translate = false) {
                    navigate("capsule/${c.id}/$date")
                }
            }
            item { ActionButton("组合一份行李胶囊", { navigate("capsulebuilder") }, Modifier.fillMaxWidth(), secondary = true, icon = "outfit") }
        }
    }
}

@Composable
internal fun TripEditor(original: Trip, state: AppState, vm: WardrobeViewModel, onBack: () -> Unit, navigate: (String) -> Unit) {
    var start by rememberSaveable { mutableStateOf(original.start) }
    var end by rememberSaveable { mutableStateOf(original.end) }
    var name by rememberSaveable { mutableStateOf(original.name) }
    var capsuleId by rememberSaveable { mutableLongStateOf(original.capsuleId) }
    var picked by rememberSaveable { mutableStateOf(longArrayOf()) }
    var deleting by rememberSaveable { mutableStateOf(false) }
    val trip = original.copy(start = start, end = end, name = name, capsuleId = capsuleId)
    EditorFrame(
        if (original.id == 0L) "添加旅行" else "调整行程", trip != original || picked.isNotEmpty(), state.busy, onBack,
        onSave = {
            val luggage = if (capsuleId == 0L) Capsule(name = name.trim().ifBlank { "旅行行李" }, systemName = name.isBlank(), extraItems = picked.toList()) else null
            vm.saveTrip(trip, luggage) { navigate("day/$start") }
        },
        canSave = start <= end && (if (capsuleId == 0L) picked.isNotEmpty() else state.data.capsules.any { it.id == capsuleId }),
    ) {
        Field("旅行名称（选填）", name, { name = it.take(40) })
        DateField("出发日期", start, { start = it; if (end < it) end = it })
        DateField("返程日期", end, { end = it })
        if (end < start) Text(localized("返程日期不能早于出发日期"), color = Pink)
        SectionTitle("这趟带什么")
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag("自选行李", capsuleId == 0L, { capsuleId = 0L })
            state.data.capsules.forEach { c ->
                Tag(c.displayName, capsuleId == c.id, { capsuleId = c.id }, translate = false)
            }
        }
        if (capsuleId == 0L) GarmentPicker(state.data, picked.toList(), { picked = it.toLongArray() })
        else state.data.capsules.find { it.id == capsuleId }?.let { c ->
            Text(state.data.pieces(c.items).joinToString(" · ") { it.displayName }, fontSize = 13.sp, color = Muted)
        }
        if (original.id != 0L) TextButton(onClick = { deleting = true }) { Text(localized("移除行程"), color = Pink) }
    }
    if (deleting) ConfirmDialog("移除这段行程？", "胶囊、穿搭计划和穿着记录都会保留。", { deleting = false }) {
        vm.deleteTrip(original.id, after = onBack)
    }
}

@Composable
internal fun EditLuggage(c: Capsule, state: AppState, vm: WardrobeViewModel, onBack: () -> Unit) {
    var picked by rememberSaveable { mutableStateOf(c.items.toLongArray()) }
    val updated = c.withItems(picked.toList())
    EditorFrame("编辑行李", picked.toList() != c.items, state.busy, onBack,
        { vm.saveCapsule(updated, success = "已更新", after = onBack) }, canSave = picked.isNotEmpty()) {
        if (updated.looks.size < c.looks.size) Text(localized("含有移出衣物的推荐组合也会移除。已保存的计划会保留。"), color = Muted)
        GarmentPicker(state.data, picked.toList(), { picked = it.toLongArray() })
    }
}

/** A travel scope narrows the picker. Switching it never changes the current draft. */
@Composable
internal fun TravelChoices(
    data: Wardrobe, date: String, preferred: Long = 0L, content: @Composable (Capsule?) -> Unit,
) {
    val tripIds = data.trips.filter { it.includes(date) }.map { it.capsuleId }.distinct()
    val options = (listOf(preferred) + tripIds).distinct().mapNotNull { id -> data.capsules.find { it.id == id } }
    var overrideId by rememberSaveable(date, preferred) { mutableStateOf<Long?>(null) }
    val selected = if (overrideId == 0L) null else options.find { it.id == overrideId } ?: options.firstOrNull()
    if (options.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(localized("衣物范围"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { c ->
                    Tag(localized("行李") + " · " + c.displayName, selected?.id == c.id, { overrideId = c.id }, translate = false)
                }
                Tag("整个衣橱", selected == null, { overrideId = 0L })
            }
        }
    }
    content(selected)
}

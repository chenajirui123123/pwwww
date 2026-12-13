package com.wardrobe.atelier.ui

import com.wardrobe.atelier.presentation.*

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.*
import com.wardrobe.atelier.*
import com.wardrobe.atelier.domain.*
import java.time.LocalDate

@Composable
fun DetailRouter(
    route: String,
    state: AppState,
    vm: WardrobeViewModel,
    onBack: () -> Unit,
    navigate: (String) -> Unit,
) {
    val parts = route.split('/')
    val id = parts.getOrNull(1)?.toLongOrNull() ?: 0
    val date = parts.getOrNull(2) ?: LocalDate.now().toString()
    val data = state.data
    when (parts[0]) {
        "shared" ->
            QuickGarmentEditor(
                Garment(image = Uri.decode(parts.getOrNull(1).orEmpty())),
                state,
                vm,
                onBack,
            )
        "garment" ->
            QuickGarmentEditor(data.garments.find { it.id == id } ?: Garment(), state, vm, onBack)
        "detail" ->
            data.garments
                .find { it.id == id }
                ?.let { LightGarmentDetail(it, data, vm, onBack, navigate) } ?: Missing(onBack)
        "outfit" -> OutfitEditor(data.outfits.find { it.id == id } ?: Outfit(), state, vm, onBack)
        "outfitdetail" ->
            data.outfits
                .find { it.id == id }
                ?.let { LightOutfitDetail(it, data, vm, onBack, navigate) } ?: Missing(onBack)
        "plan" ->
            PlanEditor(data.plans.find { it.id == id } ?: Plan(date = date), state, vm, onBack)
        "planoutfit" ->
            data.outfits
                .find { it.id == id }
                ?.let {
                    PlanEditor(
                        Plan(title = it.name, systemTitle = it.systemName, items = it.items, outfitId = it.id, date = date),
                        state,
                        vm,
                        onBack,
                    )
                } ?: Missing(onBack)
        "wear" ->
            WearEditor(data.wears.find { it.id == id } ?: Wear(date = date), state, vm, onBack)
        "wearoutfit" ->
            data.outfits
                .find { it.id == id }
                ?.let { WearEditor(Wear(items = it.items), state, vm, onBack) } ?: Missing(onBack)
        "confirm" ->
            data.plans
                .find { it.id == id }
                ?.let { p ->
                    WearEditor(
                        Wear(
                            date =
                                if (LocalDate.parse(p.date).isAfter(LocalDate.now()))
                                    LocalDate.now().toString()
                                else p.date,
                            items = p.items,
                            planId = p.id,
                            notes = p.notes,
                        ),
                        state,
                        vm,
                        onBack,
                    )
                } ?: Missing(onBack)
        "legacydetail" ->
            data.garments
                .find { it.id == id }
                ?.let { GarmentDetail(it, data, vm, onBack, navigate) } ?: Missing(onBack)
        "inspire" -> InspirationScreen(state, vm, navigate, id, onBack)
        "saved" -> SavedLooks(data, onBack, navigate)
        "compare" -> PurchaseCompare(data, onBack, navigate)
        "batch" -> BatchPhotoEntry(state, vm, onBack)
        "trips", "capsules" -> CalendarTrips(data, date, onBack, navigate)
        "trip" -> {
            val trip = if (id == 0L) Trip(capsuleId = parts.getOrNull(3)?.toLongOrNull() ?: 0L, start = date, end = date)
                else data.trips.find { it.id == id }
            if (trip == null) Missing(onBack) else TripEditor(trip, state, vm, onBack, navigate)
        }
        "luggage" -> data.capsules.find { it.id == id }?.let { EditLuggage(it, state, vm, onBack) } ?: Missing(onBack)
        "capsuleplan" -> data.capsules.find { it.id == id }?.let { c ->
            val index = parts.getOrNull(3)?.toIntOrNull()
            val look = index?.let { c.looks.getOrNull(it) }
            PlanEditor(Plan(date = date, title = if (look == null) "" else "组合 ${index + 1}",
                systemTitle = look != null, items = look.orEmpty()), state, vm, onBack, preferredCapsule = c.id, onScheduled = { navigate("day/$it") })
        } ?: Missing(onBack)
        "capsulebuilder" -> CapsuleBuilder(state, vm, onBack)
        "capsule" ->
            data.capsules
                .find { it.id == id }
                ?.let { CapsuleDetail(it, state, vm, onBack, navigate, date) } ?: Missing(onBack)
        "pickup" ->
            PickupChecklist(
                data,
                parts.getOrNull(1).orEmpty().split(',').mapNotNull { it.toLongOrNull() },
                onBack,
            )
        // Older saved navigation stacks can still point to these former detail pages.
        "calendar" -> OptionalTool("穿搭日历", onBack) { CalendarScreen(data, navigate, vm) }
        "care" -> OptionalTool("洗护记录", onBack) { CareScreen(data, navigate, vm) }
        "statistics" -> OptionalTool("主动记录的统计", onBack) { StatsScreen(data, navigate) }
        "profile" -> ProfileScreen(state, vm.accountActions, onBack, navigate) { BackupPanel(vm, state) }
        "locations" -> LocationScreen(data, vm, onBack)
        "history" -> HistoryScreen(data, onBack, navigate)
        "carehistory" -> CareHistory(data, onBack, id)
        else -> Missing(onBack)
    }
}

@Composable
private fun Missing(onBack: () -> Unit) {
    Column {
        DetailTop("记录不存在", onBack)
        EmptyPanel("记录不可用", "请返回后重试")
    }
}

@Composable
fun DetailTop(title: String, onBack: () -> Unit, translateTitle: Boolean = true) {
    Column(Modifier.fillMaxWidth().background(Paper)) {
        Row(
            Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconTap("back", "返回", onBack)
            Spacer(Modifier.width(6.dp))
            Column(Modifier.weight(1f)) {
                Text(if (translateTitle) localized(title) else title,
                    fontSize = 23.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-.5).sp,
                )
            }
            Slashes(color = Ink.copy(alpha = .25f))
        }
        HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = Line)
    }
}

@Composable
internal fun EditorFrame(
    title: String,
    dirty: Boolean,
    busy: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit,
    saveLabel: String = "保存",
    canSave: Boolean = true,
    saveOption: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val focusManager = LocalFocusManager.current
    var ask by remember { mutableStateOf(false) }
    val back: () -> Unit = {
        if (!busy) {
            if (dirty) ask = true else onBack()
        }
    }
    BackHandler { back() }
    Column(Modifier.fillMaxSize().imePadding()) {
        DetailTop(title, back)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content,
        )
        Column(Modifier.fillMaxWidth().background(Color.White).border(1.dp, Line).padding(16.dp)) {
            saveOption?.invoke()
            ActionButton(
                if (busy) "正在保存…" else saveLabel,
                {
                    focusManager.clearFocus()
                    onSave()
                },
                Modifier.fillMaxWidth(),
                enabled = !busy && canSave,
                icon = "check",
            )
        }
    }
    if (ask)
        ConfirmDialog("放弃未保存的修改？", "当前编辑内容尚未保存。", { ask = false }) {
            ask = false
            onBack()
        }
}

@Composable
internal fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    single: Boolean = true,
    numeric: Boolean = false,
) {
    AtelierTextField(
        value,
        onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(localized(label), fontSize = 13.sp) },
        singleLine = single,
        minLines = if (single) 1 else 3,
        shape = SmallPanel,
        keyboardOptions =
            KeyboardOptions(keyboardType = if (numeric) KeyboardType.Decimal else KeyboardType.Text),
    )
}

@Composable
private fun Label(text: String, code: String = "") {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(localized(text), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(10.dp))
        CodeLabel(code)
    }
}

@Composable
fun DateField(label: String, value: String, onChange: (String) -> Unit, pastOnly: Boolean = false) {
    val context = LocalContext.current
    Row(
        Modifier.fillMaxWidth()
            .clip(SmallPanel)
            .background(Color.White)
            .border(1.dp, Line, SmallPanel)
            .clickable {
                val d = runCatching { LocalDate.parse(value) }.getOrDefault(LocalDate.now())
                DatePickerDialog(
                        context,
                        { _, y, m, day -> onChange(LocalDate.of(y, m + 1, day).toString()) },
                        d.year,
                        d.monthValue - 1,
                        d.dayOfMonth,
                    )
                    .apply {
                        if (pastOnly) datePicker.maxDate = System.currentTimeMillis()
                        show()
                    }
            }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Glyph("calendar", Modifier.size(22.dp), Muted)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Micro(label)
            Text(localized(value), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Glyph("arrow", Modifier.size(18.dp))
    }
}

@Composable
private fun GarmentEditor(
    original: Garment,
    state: AppState,
    vm: WardrobeViewModel,
    onBack: () -> Unit,
) {
    var name by rememberSaveable(original.id) { mutableStateOf(original.name) }
    var category by rememberSaveable(original.id) { mutableStateOf(original.category) }
    var color by rememberSaveable(original.id) { mutableStateOf(original.color) }
    var season by rememberSaveable(original.id) { mutableStateOf(original.season) }
    var location by rememberSaveable(original.id) { mutableStateOf(original.location) }
    var brand by rememberSaveable(original.id) { mutableStateOf(original.brand) }
    var price by
        rememberSaveable(original.id) {
            mutableStateOf(if (original.price == 0.0) "" else original.price.toString())
        }
    var notes by rememberSaveable(original.id) { mutableStateOf(original.notes) }
    var image by rememberSaveable(original.id) { mutableStateOf(original.image) }
    var style by rememberSaveable(original.id) { mutableStateOf(original.style) }
    val current =
        original.copy(
            name = name,
            systemName = original.systemName && name == original.name,
            category = category,
            style = style,
            color = color,
            season = season,
            location = location,
            brand = brand,
            price = price.toDoubleOrNull() ?: 0.0,
            notes = notes,
            image = image,
        )
    val dirty = current != original || price.isNotEmpty() && price.toDoubleOrNull() == null
    val picker =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {

                vm.importImage(uri, success = null, after = { imported -> image = imported })
            } else vm.notify("已取消选择，原图片保持不变")
        }
    EditorFrame(
        if (original.id == 0L) "录入衣物" else "编辑衣物",
        dirty,
        state.busy,
        onBack,
        {
            if (price.isNotBlank() && price.toDoubleOrNull() == null) vm.error("请输入有效的价格")
            else vm.saveGarment(current, success = "衣物已保存", after = onBack)
        },
    ) {
        Box(
            Modifier.fillMaxWidth().height(220.dp).clip(Panel).clickable(enabled = !state.busy) {
                picker.launch(arrayOf("image/jpeg", "image/png", "image/webp"))
            }
        ) {
            GarmentArt(current, Modifier.fillMaxSize())
            Box(
                Modifier.align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .background(Ink, SmallPanel)
                    .padding(horizontal = 16.dp, vertical = 9.dp)
            ) {
                Text(localized(if (image.isBlank()) "＋ 从相册选择图片" else "更换图片"),
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
        Text(localized("支持 JPG / PNG / WebP，最大 5 MB。未选图片时使用分类插画。"), fontSize = 11.sp, color = Muted)
        if (image.isNotEmpty())
            TextButton(onClick = { image = "" }) {
                Text(localized("移除当前照片，使用插画"), color = Muted, fontSize = 12.sp)
            }
        Field("衣物名称 *", if (name == original.name) original.displayName else name, { name = it.take(40) })
        Label("衣物类别")
        ChipRow(Categories, category) {
            category = it
            style = ""
        }
        Label("衣物款式")
        ChipRow(
            Silhouettes.getValue(category),
            style.ifBlank { Silhouettes.getValue(category).first() },
        ) {
            style = it
        }
        Label("颜色")
        ChipRow(PaletteNames, color) { color = it }
        Label("适用季节")
        ChipRow(Seasons, season) { season = it }
        Label("收纳位置")
        ChipRow(state.data.locations, location, ::storageLabel) { location = it }
        Field("位置名称 *", storageLabel(location), { location = it.take(40) })
        Field("品牌（选填）", brand, { brand = it.take(40) })
        Field("购入价格 / 元（选填）", price, { price = it }, numeric = true)
        Field("备注（选填）", notes, { notes = it.take(500) }, single = false)
        Text(localized("新衣物默认为可穿；编辑资料不会改动已有洗护状态。"), fontSize = 11.sp, color = Muted)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
internal fun GarmentPicker(
    data: Wardrobe,
    selected: List<Long>,
    onSelect: (List<Long>) -> Unit,
    includeArchived: Boolean = false,
    capsule: Capsule? = null,
) {
    var search by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("全部") }
    val luggageIds = remember(capsule) { capsule?.items?.toSet() }
    val source =
        data.garments.filter {
            (luggageIds == null || it.id in luggageIds || it.id in selected) &&
                (includeArchived || !it.archived || it.id in selected) &&
                (category == "全部" || it.category == category) &&
                (search.isBlank() || matchesLocalized(it, search))
        }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row {
            Label("选择衣物", localized("已选 ${selected.size} 件"))
            Spacer(Modifier.weight(1f))
            if (selected.isNotEmpty())
                TextButton(
                    onClick = { onSelect(emptyList()) },
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(localized("清空"), fontSize = 12.sp)
                }
        }
        if (luggageIds != null && selected.any { it !in luggageIds })
            Text(localized("已选的行李外单品会保留。"), color = Muted, fontSize = 12.sp)
        Field("搜索衣物", search, { search = it })
        ChipRow(listOf("全部") + Categories, category) { category = it }
        if (source.isEmpty()) {
            val hint = if (search.isNotBlank() || category != "全部") "没有匹配的衣物" else "暂无可选衣物，请先在衣橱录入。"
            Text(localized(hint), color = Muted, fontSize = 13.sp)
        }
        source.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { g ->
                    val checked = g.id in selected
                    Column(
                        Modifier.weight(1f)
                            .clip(SmallPanel)
                            .background(Color.White)
                            .border(
                                if (checked) 2.dp else 1.dp,
                                if (checked) Teal else Line,
                                SmallPanel,
                            )
                            .toggleable(checked, role = Role.Checkbox) { add ->
                                onSelect(if (add) selected + g.id else selected - g.id)
                            }
                    ) {
                        Box {
                            GarmentArt(g, Modifier.fillMaxWidth().aspectRatio(1f))
                            if (checked)
                                Box(
                                    Modifier.align(Alignment.TopEnd).background(Teal).padding(3.dp)
                                ) {
                                    Glyph("check", Modifier.size(16.dp))
                                }
                        }
                        Text(g.displayName, Modifier.padding(7.dp), fontSize = 11.sp, maxLines = 2)
                        Text(
                            if (g.archived) localized("已归档") else storageLabel(g.location),
                            Modifier.padding(start = 7.dp, bottom = 7.dp),
                            fontSize = 10.sp,
                            color = if (g.archived) Pink else DeepTeal,
                            maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                        )
                    }
                }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

private fun selectedIds(text: String) = text.split(',').mapNotNull { it.toLongOrNull() }

@Composable
private fun OutfitEditor(
    original: Outfit,
    state: AppState,
    vm: WardrobeViewModel,
    onBack: () -> Unit,
) {
    var name by rememberSaveable(original.id) { mutableStateOf(original.name) }
    var occasion by rememberSaveable(original.id) { mutableStateOf(original.occasion) }
    var notes by rememberSaveable(original.id) { mutableStateOf(original.notes) }
    var selection by
        rememberSaveable(original.id) { mutableStateOf(original.items.joinToString(",")) }
    val current =
        original.copy(
            name = name,
            systemName = original.systemName && name == original.name,
            occasion = occasion,
            notes = notes,
            systemNotes = original.systemNotes && notes == original.notes,
            items = selectedIds(selection),
        )
    EditorFrame(
        if (original.id == 0L) "新建搭配" else "编辑搭配",
        current != original,
        state.busy,
        onBack,
        { vm.saveOutfit(current, success = "搭配已保存", after = onBack) },
    ) {
        OutfitMontage(
            state.data.pieces(current.items),
            Modifier.fillMaxWidth().height(160.dp).clip(Panel),
        )
        Field("搭配名称 *", if (name == original.name) original.displayName else name, { name = it.take(40) })
        Label("穿着场景")
        ChipRow(listOf("日常", "通勤", "休闲", "运动", "约会"), occasion) { occasion = it }
        GarmentPicker(state.data, current.items, { selection = it.joinToString(",") })
        Field("搭配备注", if (notes == original.notes) original.displayNotes else notes, { notes = it.take(500) }, single = false)
    }
}

@Composable
private fun PlanEditor(original: Plan, state: AppState, vm: WardrobeViewModel, onBack: () -> Unit, preferredCapsule: Long = 0L, onScheduled: ((String) -> Unit)? = null) {
    var date by rememberSaveable(original.id) { mutableStateOf(original.date) }
    var notes by rememberSaveable(original.id) { mutableStateOf(original.notes) }
    val outfits = state.data.outfits
    var manual by rememberSaveable(original.id) {
        mutableStateOf(outfits.none { it.id == original.outfitId })
    }
    // Reuse the plan's snapshot until the user actively picks a saved outfit.
    var pickedId by rememberSaveable(original.id) { mutableStateOf<Long?>(null) }
    val picked = outfits.find { it.id == pickedId }
    val base = if (picked == null) original else original.copy(
        title = picked.name, systemTitle = picked.systemName, items = picked.items, outfitId = picked.id,
    )
    var customItems by rememberSaveable(original.id) { mutableStateOf<String?>(null) }
    var customName by rememberSaveable(original.id) { mutableStateOf<String?>(null) }
    val items = customItems?.let(::selectedIds) ?: base.items
    val name = customName ?: base.title
    val useDefault = name.isBlank() && items.isNotEmpty()
    val custom = base.copy(
        items = items,
        title = if (useDefault) "自选搭配" else name.trim(),
        systemTitle = useDefault || (customName == null && base.systemTitle),
        outfitId = 0,
    )
    val current = (if (manual) custom else base).copy(date = date, notes = notes)
    var alsoFavorite by rememberSaveable(original.id) { mutableStateOf(false) }
    val alreadySaved = outfits.any(current::matchesFavorite)
    val addFavorite = alsoFavorite && !alreadySaved
    EditorFrame(
        if (original.id == 0L) "安排穿搭计划" else "调整穿搭计划",
        current != original || addFavorite || (!manual && (customItems != null || customName != null)),
        state.busy,
        onBack,
        { vm.savePlan(current, addFavorite, success = if (addFavorite) "计划已保存，搭配已收藏" else "计划已保存") {
            if (onScheduled == null) onBack() else onScheduled(date)
        } },
        canSave = current.items.isNotEmpty() && (manual || outfits.any { it.id == base.outfitId }),
        saveOption = {
            CheckOption(
                if (alreadySaved) "已收藏" else "同时收藏这套搭配",
                alreadySaved || alsoFavorite, { alsoFavorite = it }, Modifier.fillMaxWidth(),
                enabled = !state.busy && !alreadySaved && current.items.isNotEmpty(),
            )
        },
    ) {
        DateField("计划日期", date, { date = it })
        TravelChoices(state.data, date, preferredCapsule) { capsule ->
            val luggageIds = remember(capsule) { capsule?.items?.toSet() }
            val available = outfits.filter { o -> luggageIds == null || luggageIds.containsAll(o.items) || o.id == base.outfitId }
            ChipRow(listOf("自选衣物", "已有搭配"), if (manual) "自选衣物" else "已有搭配") {
                manual = it == "自选衣物"
            }
            if (!manual && capsule != null && base.items.any { it !in capsule.items })
                Text(localized("已选的行李外单品会保留。"), color = Muted, fontSize = 12.sp)
            if (manual) {
                if (capsule != null && capsule.looks.isNotEmpty()) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        capsule.looks.forEachIndexed { index, look ->
                            Tag("组合 ${index + 1}", items == look, { customItems = look.joinToString(",") })
                        }
                    }
                }
                Field("搭配名称（选填）", customName ?: base.displayTitle, { customName = it.take(40) })
                GarmentPicker(state.data, items, { customItems = it.joinToString(",") }, capsule = capsule)
            } else if (outfits.isEmpty()) {
                Text(localized("还没有保存的搭配，可切换到自选衣物。"), color = Muted)
            } else if (available.isEmpty()) {
                Text(localized("当前行李没有匹配的收藏搭配。"), color = Muted)
            } else available.forEach { o ->
                Row(
                    Modifier.fillMaxWidth()
                        .clip(SmallPanel)
                        .border(
                            if (base.outfitId == o.id) 2.dp else 1.dp,
                            if (base.outfitId == o.id) Teal else Line,
                            SmallPanel,
                        )
                        .background(Color.White)
                        .clickable {
                            if (base.outfitId != o.id) {
                                customItems = null
                                customName = null
                            }
                            pickedId = o.id
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PlanOutfitThumbnail(state.data.pieces(o.items))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(o.displayName, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(localized("${o.items.size} 件 · ${o.occasion}"), color = Muted, fontSize = 12.sp)
                    }
                    if (base.outfitId == o.id) Glyph("check", color = Teal)
                }
            }
        }
        Field("计划备注", notes, { notes = it.take(500) }, single = false)
    }
}

@Composable
private fun PlanOutfitThumbnail(pieces: List<Garment>) {
    // A list thumbnail only needs the garments. The full board's labels obscure them at this size.
    Column(Modifier.size(68.dp).clip(SmallPanel).background(Paper), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        pieces.take(4).chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.forEach { garment -> GarmentArt(garment, Modifier.weight(1f).fillMaxHeight()) }
                if (row.size == 1 && pieces.size > 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun WearEditor(original: Wear, state: AppState, vm: WardrobeViewModel, onBack: () -> Unit) {
    var date by rememberSaveable(original.id, original.planId) { mutableStateOf(original.date) }
    var notes by rememberSaveable(original.id, original.planId) { mutableStateOf(original.notes) }
    var selection by
        rememberSaveable(original.id, original.planId) {
            mutableStateOf(original.items.joinToString(","))
        }
    var ask by remember { mutableStateOf(false) }
    val current = original.copy(date = date, notes = notes, systemNotes = original.systemNotes && notes == original.notes, items = selectedIds(selection))
    if (original.voided) {
        Column {
            DetailTop("已撤销的穿着记录", onBack)
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(localized(original.date), fontSize = 26.sp, fontWeight = FontWeight.Bold)
                OutfitMontage(
                    state.data.pieces(original.items),
                    Modifier.fillMaxWidth().height(200.dp),
                )
                Text(state.data.pieces(original.items).joinToString(" · ") { it.displayName })
                Text(original.displayNotes)
                Text(localized("这条记录保留供查阅，已从统计中排除。"), color = Pink)
            }
        }
        return
    }
    EditorFrame(
        if (original.id != 0L) "编辑实际穿着" else if (original.planId != null) "确认实际穿着" else "记录实际穿着",
        current != original,
        state.busy,
        onBack,
        { vm.saveWear(current, success = "实际穿着已保存", after = onBack) },
        "保存实际穿着",
    ) {
        DateField("实际穿着日期", date, { date = it }, true)
        Text(localized("日期可为今天或过去；记录穿着不会自动改变衣物的洗护状态。"), color = Muted, fontSize = 12.sp)
        TravelChoices(state.data, date) { capsule ->
            GarmentPicker(state.data, current.items, { selection = it.joinToString(",") },
                includeArchived = original.id != 0L || original.planId != null, capsule = capsule)
        }
        Field("穿着备注", if (notes == original.notes) original.displayNotes else notes, { notes = it.take(500) }, single = false)
        if (original.id != 0L)
            TextButton(onClick = { ask = true }, enabled = !state.busy) {
                Text(localized("撤销这条穿着记录"), color = Pink)
            }
    }
    if (ask)
        ConfirmDialog("撤销这条记录？", "记录会保留并标为已撤销，统计将重新计算；洗护状态保持不变。", { ask = false }) {
            ask = false
            vm.voidWear(original.id, success = "记录已撤销", after = onBack)
        }
}

@Composable
private fun GarmentDetail(
    g: Garment,
    data: Wardrobe,
    vm: WardrobeViewModel,
    onBack: () -> Unit,
    navigate: (String) -> Unit,
) {
    var ask by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        DetailTop("衣物档案", onBack)
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { GarmentArt(g, Modifier.fillMaxWidth().height(280.dp).clip(Panel)) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(g.displayName, fontWeight = FontWeight.Black, fontSize = 25.sp)
                        Micro(
                            "${g.category} / ${g.color} / ${g.season}",
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    if (g.archived) Tag("已归档") else StatusTag(g.care)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(
                            data.wearCount(g.id).toString() to "穿着次数",
                            "${data.idleDays(g)}天" to
                                if (data.wearCount(g.id) == 0) "距录入时间" else "距上次穿着",
                            storageLabel(g.location) to "收纳位置",
                        )
                        .forEach { (n, t) ->
                            Column(
                                Modifier.weight(1f)
                                    .background(Color.White, SmallPanel)
                                    .padding(12.dp)
                            ) {
                                Micro(t)
                                Text(if (t == "收纳位置") n else localized(n),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                )
                            }
                        }
                }
            }
            item {
                Text(
                    "${localized("品牌")}: ${g.brand.ifBlank { localized("未填写") }}    ${localized("价格")}: ${if(g.price>0) "¥ %.2f".format(g.price) else localized("未填写")}",
                    fontSize = 13.sp,
                    color = Muted,
                )
                if (g.notes.isNotBlank())
                    Text(g.notes, Modifier.padding(top = 10.dp), fontSize = 14.sp)
            }
            if (!g.archived)
                item {
                    Label("洗护状态")
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Care.entries.forEach { c ->
                            Tag(
                                c.label,
                                g.care == c,
                                { vm.setCare(g.id, c, success = "洗护状态已更新", after = {}) },
                            )
                        }
                    }
                }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(
                        "编辑资料",
                        { navigate("garment/${g.id}") },
                        Modifier.weight(1f),
                        secondary = true,
                        icon = "edit",
                    )
                    ActionButton(
                        if (g.archived) "恢复衣物" else "归档衣物",
                        { ask = true },
                        Modifier.weight(1f),
                        secondary = true,
                        icon = "archive",
                    )
                }
            }
            item { SectionTitle("最近穿着") }
            val records = data.wears.filter { g.id in it.items }
            if (records.isEmpty()) item { Text(localized("尚未记录实际穿着。"), color = Muted, fontSize = 13.sp) }
            items(records.take(10), key = { it.id }) { w ->
                WearRow(w, data, { navigate("detail/${it.id}") }) { navigate("wear/${w.id}") }
            }
            item {
                SectionTitle("洗护变化", action = "全部历史") { navigate("carehistory/${g.id}") }
                val logs = data.careLogs.filter { it.garmentId == g.id }.take(3)
                if (logs.isEmpty()) Text(localized("尚无洗护变化。"), color = Muted, fontSize = 13.sp)
                logs.forEach {
                    Text("${it.time.take(16).replace('T',' ')}  ${localized(it.before.label)} → ${localized(it.after.label)}",
                        fontSize = 12.sp,
                        color = Muted,
                        modifier = Modifier.padding(vertical = 6.dp),
                    )
                }
            }
        }
    }
    if (ask)
        ConfirmDialog(
            if (g.archived) "恢复这件衣物？" else "归档这件衣物？",
            if (g.archived) "衣物将重新出现在衣橱中。" else "衣物将从在用衣橱和洗护列表移出，穿着与洗护历史继续保留。",
            { ask = false },
        ) {
            ask = false
            vm.archive(g.id, !g.archived, success = if (g.archived) "衣物已恢复" else "衣物已归档", after = {})
        }
}

@Composable
private fun OutfitDetail(
    o: Outfit,
    data: Wardrobe,
    vm: WardrobeViewModel,
    onBack: () -> Unit,
    navigate: (String) -> Unit,
) {
    var ask by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        DetailTop("搭配档案", onBack)
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                OutfitMontage(
                    data.pieces(o.items),
                    Modifier.fillMaxWidth().height(230.dp).clip(Panel),
                )
            }
            item {
                Text(o.displayName, fontWeight = FontWeight.Black, fontSize = 28.sp)
                Spacer(Modifier.height(8.dp))
                Tag(o.occasion, active = true)
                if (o.notes.isNotBlank())
                    Text(o.displayNotes, Modifier.padding(top = 12.dp), color = Muted)
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionButton(
                        "安排到日历",
                        { navigate("planoutfit/${o.id}") },
                        Modifier.weight(1f),
                        icon = "calendar",
                    )
                    ActionButton(
                        "记录已穿",
                        { navigate("wearoutfit/${o.id}") },
                        Modifier.weight(1f),
                        secondary = true,
                        icon = "check",
                    )
                }
            }
            item { SectionTitle("搭配单品", "${o.items.size} ITEMS") }
            items(data.pieces(o.items), key = { it.id }) { g ->
                Row(
                    Modifier.fillMaxWidth()
                        .background(Color.White, SmallPanel)
                        .clickable { navigate("detail/${g.id}") }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GarmentArt(g, Modifier.size(70.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(g.displayName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(storageLabel(g.location), color = Muted, fontSize = 12.sp)
                    }
                    if (g.archived) Text(localized("已归档"), color = Pink, fontSize = 12.sp)
                    else StatusTag(g.care)
                }
            }
            item {
                Row {
                    TextButton(onClick = { navigate("outfit/${o.id}") }) { Text(localized("编辑搭配")) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { ask = true }) { Text(localized("删除搭配"), color = Pink) }
                }
            }
        }
    }
    if (ask)
        ConfirmDialog("删除这套搭配？", "已经保存的计划和实际穿着记录会保留。", { ask = false }) {
            ask = false
            vm.deleteOutfit(o.id, success = "搭配已删除", after = onBack)
        }
}

@Composable
private fun OptionalTool(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconTap("back", "返回", onBack)
            Text(localized(title), fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Micro("OPTIONAL", modifier = Modifier.padding(end = 20.dp))
        }
        Box(Modifier.weight(1f)) { content() }
    }
}

package com.wardrobe.atelier.ui

import com.wardrobe.atelier.presentation.*

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import java.time.LocalDate
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.*
import com.wardrobe.atelier.*
import com.wardrobe.atelier.domain.*

@Composable
fun ProfileScreen(
    state: AppState,
    actions: AccountActions,
    navigate: (String) -> Unit,
    backupContent: @Composable () -> Unit,
) {
    val account = state.account ?: return
    var rename by remember { mutableStateOf(false) }
    var nick by rememberSaveable(account.nickname) { mutableStateOf(account.nickname) }
    var logout by remember { mutableStateOf(false) }
    var passwordDialog by remember { mutableStateOf(false) }
    var oldPass by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirmPass by remember { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf(false) }
    var period by rememberSaveable { mutableStateOf("近30天") }
    var idle by rememberSaveable { mutableStateOf("30天") }
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("profile.list"),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                Modifier.fillMaxWidth()
                    .background(Ink, Panel)
                    .registrationMarks(Teal.copy(alpha = .35f))
                    .padding(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(66.dp).background(Teal, Panel),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        account.displayNickname.take(1),
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        color = Ink,
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        account.displayNickname,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Micro(
                        when (account.username) {
                            "wardrobe_local" -> "本机空间 · 无需密码"
                            "wardrobe_demo" -> "示例衣橱"
                            else -> "@${account.username}"
                        },
                        Color(0xFFBDC8C5),
                        Modifier.padding(top = 5.dp),
                    )
                }
                IconTap("edit", "修改昵称", {
                    nick = account.nickname
                    rename = true
                }, Teal)
            }
        }
        item(key = "metrics") {
            val action = localized(if (expanded) "收起统计" else "展开统计")
            val status = localized(if (expanded) "已展开" else "已收起")
            CollectionMetrics(
                values = listOf(
                    state.data.active.size to "已录入\n衣物",
                    state.data.outfits.size to "收藏\n搭配",
                    state.data.active.map { it.location }.distinct().size to "收纳\n位置",
                ),
                modifier = Modifier.testTag("profile.metrics")
                    .semantics { stateDescription = status }
                    .clickable(role = Role.Button, onClickLabel = action) { expanded = !expanded },
            ) {
                Glyph("arrow", Modifier.size(17.dp).rotate(if (expanded) -90f else 90f), Teal)
            }
        }
        if (expanded) {
            wardrobeInsights(state.data, period, { period = it }, idle, { idle = it }, navigate)
        }
        item(key = "language") { LanguageSelector() }
        item(key = "favorites") { ProfileRow("outfit", "收藏的搭配") { navigate("saved") } }
        item { ProfileRow("clock", "穿着历史") { navigate("history") } }
        item { ProfileRow("care", "洗护历史") { navigate("carehistory") } }
        item { ProfileRow("archive", "收纳位置") { navigate("locations") } }
        if (account.username !in setOf("wardrobe_demo", "wardrobe_local"))
            item { ProfileRow("user", "修改密码", modifier = Modifier.testTag("profile.password.open")) { passwordDialog = true } }
        item { backupContent() }
        item {
            Column(
                Modifier.background(Color.White, Panel).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                Text(localized("卸载应用或清除应用数据会移除本机内容，请提前导出备份。"), color = Pink, fontSize = 12.sp)
            }
        }
        item {
            ActionButton("退出当前账号", { logout = true }, Modifier.fillMaxWidth().testTag("profile.logout.open"), secondary = true, enabled = !state.busy)
        }
    }
    if (rename)
        AlertDialog(
            onDismissRequest = { rename = false },
            shape = Panel,
            title = { Text(localized("修改昵称")) },
            text = {
                AtelierTextField(
                    if (nick == account.nickname) account.displayNickname else nick,
                    { nick = it.take(20) },
                    singleLine = true,
                    label = { Text(localized("昵称")) },
                    modifier = Modifier.testTag("profile.rename.input"),
                )
            },
            dismissButton = { TextButton(onClick = { rename = false }) { Text(localized("取消")) } },
            confirmButton = {
                TextButton(
                    enabled = !state.busy,
                    onClick = {
                        if (nick == account.nickname) rename = false
                        else actions.updateNickname(nick) { rename = false }
                    },
                    modifier = Modifier.testTag("profile.rename.save"),
                ) {
                    Text(localized("保存"))
                }
            },
        )
    if (passwordDialog)
        AlertDialog(
            onDismissRequest = {
                passwordDialog = false
                oldPass = ""
                newPass = ""
                confirmPass = ""
            },
            shape = Panel,
            title = { Text(localized("修改密码")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AtelierTextField(
                        oldPass,
                        { oldPass = it },
                        singleLine = true,
                        label = { Text(localized("原密码")) },
                        modifier = Modifier.testTag("profile.password.old"),
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    AtelierTextField(
                        newPass,
                        { newPass = it },
                        singleLine = true,
                        label = { Text(localized("新密码，至少 8 位")) },
                        modifier = Modifier.testTag("profile.password.new"),
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    AtelierTextField(
                        confirmPass,
                        { confirmPass = it },
                        singleLine = true,
                        label = { Text(localized("确认新密码")) },
                        modifier = Modifier.testTag("profile.password.confirm"),
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        passwordDialog = false
                        oldPass = ""
                        newPass = ""
                        confirmPass = ""
                    }
                ) {
                    Text(localized("取消"))
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.busy,
                    modifier = Modifier.testTag("profile.password.save"),
                    onClick = {
                        actions.changePassword(oldPass, newPass, confirmPass) {
                            passwordDialog = false
                            oldPass = ""
                            newPass = ""
                            confirmPass = ""
                        }
                    },
                ) {
                    Text(localized("保存"))
                }
            },
        )
    if (logout)
        ConfirmDialog("退出当前账号？", "本机衣物与历史记录仍然保留，再次进入同一空间即可查看。", { logout = false }) {
            logout = false
            actions.logout()
        }
}

private fun LazyListScope.wardrobeInsights(
    data: Wardrobe,
    period: String,
    selectPeriod: (String) -> Unit,
    idle: String,
    selectIdle: (String) -> Unit,
    navigate: (String) -> Unit,
) {
    val since = if (period == "近30天") LocalDate.now().minusDays(29).toString() else "0000"
    val wears = data.wears.filter { !it.voided && it.date >= since }
    val active = data.active
    val worn = active.count { g -> wears.any { g.id in it.items } }
    val percentage = if (active.isEmpty()) 0 else worn * 100 / active.size
    val frequencies =
        active
            .map { g -> g to wears.count { g.id in it.items } }
            .sortedWith(
                compareByDescending<Pair<Garment, Int>> { it.second }.thenBy { it.first.id }
            )
    item(key = "insights-heading") { ModuleHeading("衣橱观察") }
    item { ChipRow(listOf("近30天", "全部时间"), period, onSelect = selectPeriod) }
    item {
        Row(
            Modifier.fillMaxWidth()
                .clip(Panel)
                .background(Ink)
                .registrationMarks(Color.White.copy(alpha = .16f))
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(108.dp), contentAlignment = Alignment.Center) {
                UtilizationRing(percentage / 100f, Modifier.fillMaxSize())
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Numeral("$percentage%", size = 34.sp, color = Color.White)
                    Micro("RECORDED", Teal)
                }
            }
            Spacer(Modifier.width(24.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Micro("穿着记录覆盖", Color(0xFFBBC9C5))
                Numeral("$worn / ${active.size}", size = 38.sp, color = Color.White)
                Text(localized("${period}有穿着记录的衣物"), color = Color(0xFFBBC9C5), fontSize = 11.sp)
            }
        }
    }
    item {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                    wears.size.toString() to "穿着记录",
                    data.active.size.toString() to "在用衣物",
                    data.garments.count { it.archived }.toString() to "归档保留",
                )
                .forEach { (n, t) ->
                    Column(
                        Modifier.weight(1f).background(Color.White, SmallPanel).padding(14.dp)
                    ) {
                        Micro(t)
                        Numeral(n, size = 34.sp)
                    }
                }
        }
    }
    item { SectionTitle("类别分布") }
    item {
        Column(
            Modifier.background(Color.White, Panel).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Categories.forEach { c ->
                val n = active.count { it.category == c }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(localized(c), fontSize = 12.sp, modifier = Modifier.width(52.dp))
                    RatioBar(
                        if (active.isEmpty()) 0f else n.toFloat() / active.size,
                        Modifier.weight(1f).height(6.dp),
                    )
                    Text(localized(n.toString()),
                        Modifier.width(30.dp).padding(start = 10.dp),
                        fontFamily = TechnicalFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Text(localized("类别和记录覆盖仅统计未归档衣物。"), fontSize = 11.sp, color = Muted)
        }
    }
    item { SectionTitle("记录较多的单品") }
    if (frequencies.none { it.second > 0 })
        item { Text(localized("主动记录穿着后，这里会展示登记次数。"), color = Muted, fontSize = 13.sp) }
    items(frequencies.filter { it.second > 0 }.take(5), key = { "rank/${it.first.id}" }) { (g, n) ->
        Row(
            Modifier.fillMaxWidth()
                .background(Color.White, SmallPanel)
                .clickable { navigate("detail/${g.id}") }
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GarmentArt(g, Modifier.size(54.dp))
            Spacer(Modifier.width(12.dp))
            Text(g.displayName, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Numeral("$n", size = 30.sp, color = Pink)
            Text(localized(" 次"), fontSize = 12.sp, color = Muted)
        }
    }
    item {
        SectionTitle("重新发现")
        ChipRow(listOf("30天", "60天", "90天"), idle, onSelect = selectIdle)
        Spacer(Modifier.height(8.dp))
        Text(localized("距离最后记录的天数；没有记录时从录入日计算。没有登记不代表没有穿过。"), fontSize = 11.sp, color = Muted)
    }
    val forgotten =
        active
            .filter { data.idleDays(it) >= idle.removeSuffix("天").toInt() }
            .sortedByDescending { data.idleDays(it) }
    if (forgotten.isEmpty())
        item { Text(localized("没有超过 $idle 未更新穿着记录的衣物。"), fontSize = 13.sp, color = Muted) }
    items(forgotten, key = { "idle/${it.id}" }) { g ->
        Row(
            Modifier.fillMaxWidth()
                .background(Color.White, SmallPanel)
                .clickable { navigate("detail/${g.id}") }
                .padding(12.dp)
        ) {
            Text(g.displayName, Modifier.weight(1f), fontSize = 14.sp)
            Text(localized("${data.idleDays(g)} 天无记录"), color = Pink, fontSize = 12.sp)
        }
    }
    item {
        Text(localized("统计以有效实际穿着记录为依据，计划不计入次数。撤销记录后会即时重算，历史不会自动过期。"),
            color = Muted,
            fontSize = 11.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
fun ProfileRow(icon: String, title: String, subtitle: String = "", modifier: Modifier = Modifier, translate: Boolean = true, onClick: () -> Unit) {
    Row(
        modifier.fillMaxWidth()
            .background(Color.White, SmallPanel)
            .border(1.dp, Line, SmallPanel)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(42.dp).background(Paper, SmallPanel),
            contentAlignment = Alignment.Center,
        ) {
            Glyph(icon, Modifier.size(23.dp), DeepTeal)
        }
        Spacer(Modifier.width(15.dp))
        Column(Modifier.weight(1f)) {
            Text(if (translate) localized(title) else title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            if (subtitle.isNotBlank()) Text(if (translate) localized(subtitle) else subtitle, color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }
        Glyph("arrow", Modifier.size(18.dp), Muted)
    }
}

@Composable
fun LocationScreen(data: Wardrobe, vm: WardrobeViewModel, onBack: () -> Unit) {
    var value by rememberSaveable { mutableStateOf("") }
    var editing by remember { mutableStateOf<String?>(null) }
    var editValue by remember { mutableStateOf("") }
    var removing by remember { mutableStateOf<String?>(null) }
    Column(Modifier.fillMaxSize()) {
        DetailTop("收纳位置", onBack)
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AtelierTextField(
                        value,
                        { value = it.take(40) },
                        label = { Text(localized("新位置名称")) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = SmallPanel,
                    )
                    ActionButton(
                        "添加",
                        { vm.addLocation(value, success = "位置已添加", after = { value = "" }) },
                    )
                }
            }
            item { Text(localized("重命名位置会同步更新相关衣物，不改变洗护状态。"), fontSize = 12.sp, color = Muted) }
            items(data.locations) { name ->
                Row(
                    Modifier.fillMaxWidth().background(Color.White, SmallPanel).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(storageLabel(name), fontWeight = FontWeight.Bold)
                        Text(
                            localized("${data.garments.count{it.location==name}} 件衣物（含归档）"),
                            color = Muted,
                            fontSize = 12.sp,
                        )
                    }
                    IconTap(
                        "edit",
                        localized("重命名") + " " + storageLabel(name),
                        {
                            editing = name
                            editValue = name
                        },
                    )
                    IconTap("close", localized("删除") + " " + storageLabel(name), { removing = name })
                }
            }
        }
    }
    if (editing != null)
        AlertDialog(
            onDismissRequest = { editing = null },
            shape = Panel,
            title = { Text(localized("重命名位置")) },
            text = { AtelierTextField(if (editValue == editing) storageLabel(editValue) else editValue, { editValue = it.take(40) }, singleLine = true) },
            dismissButton = { TextButton(onClick = { editing = null }) { Text(localized("取消")) } },
            confirmButton = {
                TextButton(
                    onClick = {
                        val old = editing!!
                        vm.renameLocation(old, editValue, success = "位置已更新", after = { editing = null })
                    }
                ) {
                    Text(localized("保存"))
                }
            },
        )
    if (removing != null)
        ConfirmDialog("删除这个位置？", "仍有关联衣物的位置不能删除，请先移动相关衣物。", { removing = null }) {
            val name = removing!!
            removing = null
            vm.deleteLocation(name, success = "位置已删除", after = {})
        }
}

@Composable
fun HistoryScreen(data: Wardrobe, onBack: () -> Unit, navigate: (String) -> Unit) {
    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    var showVoided by rememberSaveable { mutableStateOf(true) }
    val records =
        data.wears.filter {
            (from.isBlank() || it.date >= from) &&
                (to.isBlank() || it.date <= to) &&
                (showVoided || !it.voided)
        }
    Column(Modifier.fillMaxSize()) {
        DetailTop("穿着历史", onBack)
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        DateField("起始日期", from.ifBlank { "不限" }, { from = it })
                    }
                    Box(Modifier.weight(1f)) { DateField("结束日期", to.ifBlank { "不限" }, { to = it }) }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(localized("显示已撤销记录"), fontSize = 13.sp)
                    Switch(showVoided, { showVoided = it })
                    Spacer(Modifier.weight(1f))
                    TextButton(
                        onClick = {
                            from = ""
                            to = ""
                        }
                    ) {
                        Text(localized("清除日期"))
                    }
                }
            }
            if (from.isNotBlank() && to.isNotBlank() && from > to)
                item { Text(localized("起始日期不能晚于结束日期"), color = Pink) }
            item {
                ActionButton(
                    "记录实际穿着",
                    { navigate("wear/0") },
                    Modifier.fillMaxWidth(),
                    icon = "plus",
                )
            }
            if (records.isEmpty()) item { EmptyPanel("没有符合条件的记录", "历史会一直保留，可试着调整日期范围。") }
            items(records, key = { it.id }) { w -> WearRow(w, data, { navigate("detail/${it.id}") }) { navigate("wear/${w.id}") } }
        }
    }
}

@Composable
fun CareHistory(data: Wardrobe, onBack: () -> Unit, garmentId: Long = 0) {
    var from by rememberSaveable { mutableStateOf("") }
    var to by rememberSaveable { mutableStateOf("") }
    val logs =
        data.careLogs.filter {
            (garmentId == 0L || it.garmentId == garmentId) &&
                (from.isBlank() || it.time.take(10) >= from) &&
                (to.isBlank() || it.time.take(10) <= to)
        }
    Column(Modifier.fillMaxSize()) {
        DetailTop("洗护历史", onBack)
        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        DateField("起始日期", from.ifBlank { "不限" }, { from = it })
                    }
                    Box(Modifier.weight(1f)) { DateField("结束日期", to.ifBlank { "不限" }, { to = it }) }
                }
                TextButton(
                    onClick = {
                        from = ""
                        to = ""
                    }
                ) {
                    Text(localized("清除日期"))
                }
            }
            if (from.isNotBlank() && to.isNotBlank() && from > to)
                item { Text(localized("起始日期不能晚于结束日期"), color = Pink) }
            if (logs.isEmpty()) item { EmptyPanel("暂无洗护变化", "每次实际状态变更都会在这里留下记录。") }
            items(logs, key = { it.id }) { log ->
                val g = data.garments.find { it.id == log.garmentId }
                Row(
                    Modifier.background(Color.White, SmallPanel).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (g != null) GarmentArt(g, Modifier.size(58.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(g?.displayName ?: localized("历史衣物"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(localized("${log.before.label} → ${log.after.label}"),
                            color = Ink,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                        Micro(
                            log.time.take(16).replace('T', ' '),
                            modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
            }
        }
    }
}

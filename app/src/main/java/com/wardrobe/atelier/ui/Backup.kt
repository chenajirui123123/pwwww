package com.wardrobe.atelier.ui

import com.wardrobe.atelier.presentation.*

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wardrobe.atelier.*
import java.time.LocalDate

@Composable
fun BackupPanel(vm: WardrobeViewModel, state: AppState) {
    var mode by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    val export =
        rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/octet-stream")
        ) { uri ->
            val secret = pass
            pass = ""
            mode = ""
            if (uri != null) vm.exportBackup(uri, secret, success = "加密备份已导出", after = {})
            else vm.notify("已取消导出")
        }
    val restore =
        rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val secret = pass
            pass = ""
            mode = ""
            if (uri != null) vm.importBackup(uri, secret, success = "备份已恢复", after = {})
            else vm.notify("已取消恢复")
        }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ProfileRow("archive", "导出加密备份", "衣物、照片、搭配、行李与记录") { mode = "export" }
        ProfileRow("clock", "从备份恢复", "需要备份口令，会替换当前账号内容") { mode = "restore" }
    }
    if (mode.isNotEmpty())
        AlertDialog(
            onDismissRequest = {
                mode = ""
                pass = ""
            },
            shape = Panel,
            title = { Text(localized(if (mode == "export") "设置备份口令" else "恢复加密备份")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(localized(if (mode == "export") "至少 8 位。请记住口令，恢复时需要输入；账号密码不会写入备份。此备份供轻量版恢复使用。"
                        else "恢复会替换当前账号的衣物、搭配、行李胶囊和历史。支持旧版衣序备份；旧备份不含行李胶囊。其他账号不受影响，建议先备份当前数据。"))
                    AtelierTextField(
                        pass,
                        { pass = it },
                        singleLine = true,
                        label = { Text(localized("备份口令")) },
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mode = ""
                        pass = ""
                    }
                ) {
                    Text(localized("取消"))
                }
            },
            confirmButton = {
                TextButton(
                    enabled = pass.length >= 8 && !state.busy,
                    onClick = {
                        if (mode == "export") export.launch("${localized("衣序")}_${LocalDate.now()}.yixu")
                        else restore.launch(arrayOf("*/*"))
                    },
                ) {
                    Text(localized(if (mode == "export") "选择保存位置" else "确认替换并选择备份"), color = Pink)
                }
            },
        )
}

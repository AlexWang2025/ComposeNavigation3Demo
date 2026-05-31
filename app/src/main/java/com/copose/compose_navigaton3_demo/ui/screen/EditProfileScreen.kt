package com.copose.compose_navigaton3_demo.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 编辑资料页 — 演示 Navigation 3 的【返回拦截】+ 编辑结果回传
 *
 * 核心知识点：
 *   BackHandler 拦截系统返回键 → 当表单内容已修改（isDirty）时，
 *   弹出 AlertDialog 询问"是否放弃修改？"，用户确认后才真正执行 onBack。
 *
 *   保存修改 → 通过 onSaved 将 (userId, newName) 回传 → Channel → ViewModel 更新 State
 *   → 首页用户列表实时刷新，形成完整闭环。
 *
 * 这在生产中的典型场景：编辑表单、新建/修改未保存时防误返回。
 *
 * @param userId  来自类型安全路由的用户 ID
 * @param currentName  当前用户名（路由携带）
 * @param onSaved  保存成功回调，将 (userId, newName) 回传给 ViewModel
 * @param onBack  确认返回后的回调（移除 backStack 顶层）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    modifier: Modifier = Modifier,
    userId: Int,
    currentName: String,
    onSaved: (Int, String) -> Unit = { _, _ -> },
    onBack: () -> Unit
) {
    // 表单状态
    var nameText by remember { mutableStateOf(currentName) }
    val isDirty = nameText != currentName

    // ── 返回拦截核心：按返回键时若已修改则弹框 ──
    var showDiscardDialog by remember { mutableStateOf(false) }

    // 拦截系统 Back 键
    BackHandler(enabled = isDirty) {
        showDiscardDialog = true
    }

    // 放弃修改确认对话框
    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("放弃修改？") },
            text = { Text("当前编辑的内容尚未保存，确定要放弃吗？") },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("放弃")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDiscardDialog = false }) {
                    Text("继续编辑")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("编辑资料") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isDirty) {
                            // 工具栏返回键同样需要拦截
                            showDiscardDialog = true
                        } else {
                            onBack()
                        }
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
        ) {
            Text(
                text = "返回拦截演示",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "修改下方内容后，按返回键或左上角返回按钮，" +
                        "将弹出确认对话框。这是 Navigation 3 中处理\"脏表单\"的标准方式。",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = nameText,
                onValueChange = { nameText = it },
                label = { Text("用户名") },
                supportingText = {
                    val status = if (isDirty) "已修改 (未保存)" else "未修改"
                    Text(status)
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "用户 ID: $userId",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // 保存修改：将编辑结果通过 onSaved 回传给 ViewModel
                    // ViewModel 会同步更新 Repository 缓存 + State，
                    // 首页的用户列表会立即反映更改
                    onSaved(userId, nameText)
                    onBack()
                },
                enabled = isDirty,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存修改")
            }
        }
    }
}

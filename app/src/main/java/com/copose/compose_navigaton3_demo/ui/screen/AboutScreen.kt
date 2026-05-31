package com.copose.compose_navigaton3_demo.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 关于页（底部导航第三个 Tab）
 */
@Composable
fun AboutScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Compose Navigation 3 Demo", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Version 1.0", fontSize = 14.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        FeatureCard(
            title = "已实现的 Navigation 3 特性",
            items = listOf(
                "类型安全路由 (Type-Safe Navigation)",
                "基础类型传参 (userId: Int)",
                "复杂对象传参 (OrderBean 序列化)",
                "底部导航多 Tab (Bottom Navigation)",
                "页面过渡动画 (Slide + Fade)",
                "页面间结果回传 (Delete → Refresh)",
                "返回拦截 & 脏表单确认 (BackHandler)",
                "Deep Link 深度链接 (nav3demo://)",
                "商城结算嵌套导航 (MallScreen 3 步流程)",
                "Shared Element Transition (AnimatedContent 模拟)",
                "多返回栈 (per-tab scoped backstack)",
                "AnimatedContent 深度定制 (scale+slide+fade+SizeTransform)",
                "MVI 架构 (Action → State → UI)",
                "Hilt 依赖注入 + ViewModel",
                "返回栈管理 (SnapshotStateList)"
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        FeatureCard(
            title = "待扩展的特性",
            items = listOf(
                "Navigation 3 KSP 自动代码生成",
                "横竖屏状态保存与恢复",
                "真实 SharedElement API (SharedTransitionLayout)",
                "Dialog / BottomSheet 导航"
            )
        )
    }
}

@Composable
private fun FeatureCard(title: String, items: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            items.forEachIndexed { index, item ->
                Text(
                    text = "•  $item",
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    lineHeight = 22.sp
                )
                if (index < items.lastIndex) {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

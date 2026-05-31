package com.copose.compose_navigaton3_demo.ui.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 用户头像画廊 — 演示【Shared Element Transition + AnimatedContent】
 *
 * 核心知识点：
 *   1. Shared Element Transition：点击小头像 → 全屏大图，视觉上头像"放大"过渡
 *   2. AnimatedContent 深度定制：scale + slide + fade 组合，带 SizeTransform
 *   3. 图片列表 → 详情大图的动画衔接
 *
 * 实现方式：
 *   - 由于 Navigation 3 + Compose 尚未原生支持 SharedElement，
 *     这里使用 AnimatedContent + scaleIn/scaleOut 模拟"共享元素"效果，
 *     从小网格卡片过渡到全屏大图详情，视觉上非常接近 SharedElement。
 *   - 用 selectedIndex 状态在"网格"和"详情"两个状态间切换，
 *     AnimatedContent 自动执行 enter/exit 动画。
 *
 * @param userId  用户 ID（路由携带）
 * @param userName 用户名（路由携带）
 * @param onBack  返回回调
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserGalleryScreen(
    modifier: Modifier = Modifier,
    userId: Int,
    userName: String,
    onBack: () -> Unit
) {
    // ── 状态：-1 = 网格模式，>=0 = 选中某张图进入详情模式 ──
    var selectedIndex by remember { mutableIntStateOf(-1) }

    val avatarColors = rememberAvatarColors()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(if (selectedIndex < 0) "$userName 的头像画廊" else "头像详情")
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (selectedIndex >= 0) {
                            selectedIndex = -1 // 回到网格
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
        // ── AnimatedContent 驱动的"共享元素"过渡 ──
        AnimatedContent(
            targetState = selectedIndex,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            transitionSpec = {
                if (targetState >= 0) {
                    // 进入详情：放大 + 淡入 + 从右侧滑入
                    (scaleIn(
                        initialScale = 0.3f,
                        animationSpec = tween(400)
                    ) + fadeIn(tween(400)) + slideInHorizontally(
                        initialOffsetX = { it / 2 },
                        animationSpec = tween(400)
                    )).togetherWith(
                        // 退出网格：缩小 + 淡出
                        scaleOut(targetScale = 0.3f, animationSpec = tween(300)) +
                                fadeOut(tween(300))
                    )
                } else {
                    // 返回网格：从左侧滑入 + 淡入
                    (fadeIn(tween(400)) + slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = tween(400)
                    )).togetherWith(
                        // 退出详情：缩小 + 淡出 + 向右滑出
                        scaleOut(targetScale = 0.3f, animationSpec = tween(300)) +
                                fadeOut(tween(300)) +
                                slideOutHorizontally(
                                    targetOffsetX = { it / 2 },
                                    animationSpec = tween(300)
                                )
                    )
                }.using(SizeTransform(clip = false))
            },
            label = "GalleryTransition"
        ) { currentSelection ->
            if (currentSelection < 0) {
                // ── 网格模式 ──
                GalleryGrid(
                    userName = userName,
                    colors = avatarColors,
                    onAvatarClick = { selectedIndex = it }
                )
            } else {
                // ── 详情模式（全屏大图） ──
                AvatarDetail(
                    userName = userName,
                    index = currentSelection,
                    color = avatarColors[currentSelection],
                    totalCount = avatarColors.size
                )
            }
        }
    }
}

/** 9 个头像颜色（模拟用户的多张头像） */
@Composable
private fun rememberAvatarColors(): List<Color> = remember {
    listOf(
        Color(0xFF5C6BC0), // 靛蓝
        Color(0xFF26A69A), // 青绿
        Color(0xFFEF5350), // 红
        Color(0xFFFFA726), // 橙
        Color(0xFFAB47BC), // 紫
        Color(0xFF66BB6A), // 绿
        Color(0xFF42A5F5), // 蓝
        Color(0xFFEC407A), // 粉
        Color(0xFF8D6E63)  // 棕
    )
}

// ──────────────────────────────────────────────────────────────────────────────────
//  网格模式
// ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun GalleryGrid(
    userName: String,
    colors: List<Color>,
    onAvatarClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 说明文字
        Text(
            text = "点击任意头像查看大图\n（模拟 Shared Element Transition）",
            fontSize = 14.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(colors.indices.toList()) { index ->
                AvatarGridItem(
                    index = index,
                    userName = userName,
                    color = colors[index],
                    onClick = { onAvatarClick(index) }
                )
            }
        }
    }
}

@Composable
private fun AvatarGridItem(
    index: Int,
    userName: String,
    color: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        listOf(color, color.copy(alpha = 0.7f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // 圆形头像缩略图
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "#${index + 1}",
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  详情模式（全屏大图，模拟 Shared Element 的目标状态）
// ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun AvatarDetail(
    userName: String,
    index: Int,
    color: Color,
    totalCount: Int
) {
    var showOverlay by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // 大图背景
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(color, color.copy(alpha = 0.4f), Color(0xFF1A1A2E))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // 大号头像（Shared Element 的"目标"）
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userName.take(1),
                        fontSize = 72.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = userName,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "头像 ${index + 1} / $totalCount",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 技术说明
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.15f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Shared Element Transition 模拟",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "通过 AnimatedContent 的 scale + fade + slide 组合，" +
                                    "实现从网格缩略图到全屏大图的平滑过渡。" +
                                    "\n\n在真实项目中可使用 sharedElement() + " +
                                    "SharedTransitionLayout 实现真正的共享元素动画。",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            lineHeight = 20.sp
                        )
                    }
                }
            }
        }

        // 左下角提示
        AnimatedVisibility(
            visible = showOverlay,
            enter = fadeIn(tween(300)),
            exit = fadeOut(tween(300))
        ) {
            Text(
                text = "按返回键回到画廊网格",
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
            )
        }
    }
}

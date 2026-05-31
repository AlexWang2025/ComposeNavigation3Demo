package com.copose.compose_navigaton3_demo

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.copose.compose_navigaton3_demo.model.AppRoute
import com.copose.compose_navigaton3_demo.model.AppRoute.Companion.fromDeepLink
import com.copose.compose_navigaton3_demo.model.AppRoute.Companion.toKey
import com.copose.compose_navigaton3_demo.model.AppRoute.Companion.toRoute
import com.copose.compose_navigaton3_demo.ui.screen.MallScreen
import com.copose.compose_navigaton3_demo.ui.screen.EditProfileScreen
import com.copose.compose_navigaton3_demo.ui.screen.HomeScreen
import com.copose.compose_navigaton3_demo.ui.screen.OrderDetailScreen
import com.copose.compose_navigaton3_demo.ui.screen.UserDetailScreen
import com.copose.compose_navigaton3_demo.ui.screen.UserGalleryScreen
import com.copose.compose_navigaton3_demo.ui.theme.ComposeNavigaton3DemoTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.channels.Channel

/**
 * 应用入口 Activity（Navigation 3 完整特性演示）
 *
 * 特性清单：
 * 1.  类型安全路由：@Serializable sealed interface AppRoute
 * 2.  页面过渡动画：AnimatedVisibility (slide + fade)
 * 3.  页面结果回传：Channel<Int> 传递删除用户结果
 * 4.  底部导航：3 Tab 切换，状态保留
 * 5.  返回拦截：EditProfileScreen 脏表单 + BackHandler
 * 6.  Deep Link：nav3demo:// 自定义 scheme 解析
 * 7.  嵌套导航：MallScreen 3 步子导航
 * 8.  Shared Element Transition：UserGalleryScreen AnimatedContent 模拟
 * 9.  多返回栈：每个 Tab 独立 backStack，切换 Tab 保留各自导航状态
 * 10. AnimatedContent 深度定制：UserGallery 内 scale+slide+fade+SizeTransform
 *
 * 导航架构（多返回栈）：
 *   tabBackStacks[0] 用户Tab  ├── Home → UserDetail → EditProfile → UserGallery
 *   tabBackStacks[1] 商城Tab  ├── Home → GoodsMall
 *   tabBackStacks[2] 关于Tab  └── Home（单一页）
 *
 *   切换 Tab 时各自 backStack 保留不动，返回栈不会互相污染。
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    /** 保存从 Deep Link 解析出的初始路由 */
    private var pendingDeepLinkRoute: AppRoute? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        handleDeepLink(intent)

        setContent {
            // ── 多返回栈：每个 Tab 独立 backStack ──
            val tabBackStacks = remember {
                listOf(
                    mutableStateListOf(AppRoute.Home.toKey()), // Tab 0: 用户
                    mutableStateListOf(AppRoute.Home.toKey()), // Tab 1: 商城
                    mutableStateListOf(AppRoute.Home.toKey())  // Tab 2: 关于
                )
            }
            var selectedTab by rememberSaveable { mutableIntStateOf(0) }
            // 用户删除结果通道，使用CONFLATED模式确保仅保留最新未处理的消息，避免队列积压，Int值代表用户id
            val deletedUserChannel = remember { Channel<Int>(Channel.CONFLATED) }
            // 用于发送用户ID和更新内容的通道，使用CONFLATED模式确保仅保留最新未处理的消息，避免队列积压
            val updatedUserChannel = remember { Channel<Pair<Int, String>>(Channel.CONFLATED) }

            // Deep Link 覆盖当前 Tab 的 backStack 首页
            LaunchedEffect(pendingDeepLinkRoute) {
                pendingDeepLinkRoute?.let { route ->
                    tabBackStacks[selectedTab].clear()
                    tabBackStacks[selectedTab].add(route.toKey())
                }
                pendingDeepLinkRoute = null
            }

            ComposeNavigaton3DemoTheme {
                NavDisplay(tabBackStacks[selectedTab]) { key ->
                    val route = try {
                        key.toRoute()
                    } catch (_: Exception) {
                        AppRoute.Home
                    }

                    NavEntry(key) {
                        var pageVisible by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) { pageVisible = true }

                        AnimatedVisibility(
                            visible = pageVisible,
                            enter = slideInHorizontally(
                                initialOffsetX = { it },
                                animationSpec = tween(350)
                            ) + fadeIn(tween(350)),
                            exit = slideOutHorizontally(
                                targetOffsetX = { -it / 3 },
                                animationSpec = tween(300)
                            ) + fadeOut(tween(300))
                        ) {
                            // 辅助函数：在当前 Tab 的 backStack 中 push 新页面
                            // 使用 tabBackStacks[selectedTab] 在调用时动态获取，避免闭包捕获过期引用
                            fun push(route: AppRoute) {
                                tabBackStacks[selectedTab].add(route.toKey())
                            }
                            // 辅助函数：pop 当前页面
                            fun pop() {
                                val stack = tabBackStacks[selectedTab]
                                if (stack.size > 1) {
                                    stack.removeAt(stack.lastIndex)
                                }
                            }

                            when (route) {
                                // ── 首页 ──
                                is AppRoute.Home -> {
                                    HomeScreen(
                                        onUserClick = { userId ->
                                            push(AppRoute.UserDetail(userId))
                                        },
                                        onEditClick = { userId, currentName ->
                                            push(AppRoute.EditProfile(userId, currentName))
                                        },
                                        onGalleryClick = { userId, userName ->
                                            push(AppRoute.UserGallery(userId, userName))
                                        },
                                        onCheckoutClick = { productName, productPrice ->
                                            // 在调用时读取 selectedTab，确保始终操作当前激活 Tab 的 backStack
                                            tabBackStacks[selectedTab].add(
                                                AppRoute.GoodsMall(productName, productPrice).toKey()
                                            )
                                        },
                                        deletedUserChannel = deletedUserChannel,
                                        updatedUserChannel = updatedUserChannel,
                                        selectedTab = selectedTab,
                                        onTabChange = { selectedTab = it },
                                        tabBackStacks = tabBackStacks
                                    )
                                }

                                // ── 用户详情 ──
                                is AppRoute.UserDetail -> {
                                    UserDetailScreen(
                                        userId = route.userId,
                                        onBack = { pop() },
                                        onUserDeleted = { deletedId ->
                                            deletedUserChannel.trySend(deletedId)
                                            pop()
                                        }
                                    )
                                }

                                // ── 订单详情 ──
                                is AppRoute.OrderDetail -> {
                                    OrderDetailScreen(
                                        order = route.order,
                                        onBack = { pop() }
                                    )
                                }

                                // ── 编辑资料 ──
                                is AppRoute.EditProfile -> {
                                    EditProfileScreen(
                                        userId = route.userId,
                                        currentName = route.currentName,
                                        onSaved = { userId, newName ->
                                            updatedUserChannel.trySend(userId to newName)
                                        },
                                        onBack = { pop() }
                                    )
                                }

                                // ── 商城结算流程（数据闭环） ──
                                is AppRoute.GoodsMall -> {
                                    MallScreen(
                                        productName = route.productName,
                                        productPrice = route.productPrice,
                                        onBack = { pop() }
                                    )
                                }

                                // ── 用户头像画廊（Shared Element + AnimatedContent） ──
                                is AppRoute.UserGallery -> {
                                    UserGalleryScreen(
                                        userId = route.userId,
                                        userName = route.userName,
                                        onBack = { pop() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleDeepLink(intent)
    }

    private fun handleDeepLink(intent: Intent) {
        val uri = intent.data?.toString() ?: return
        val route = fromDeepLink(uri) ?: return
        pendingDeepLinkRoute = route
    }
}

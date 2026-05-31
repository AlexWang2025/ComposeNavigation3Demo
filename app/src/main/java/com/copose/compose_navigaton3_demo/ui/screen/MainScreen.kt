package com.copose.compose_navigaton3_demo.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.copose.compose_navigaton3_demo.ui.component.UserCard
import com.copose.compose_navigaton3_demo.viewmodel.MainViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

/**
 * 首页（含 Bottom Navigation + 多返回栈支持）
 *
 * 多返回栈架构：
 *   - 每个 Tab 拥有独立的 backStack（tabBackStacks[0/1/2]）
 *   - 切换 Tab 时不会丢失之前的导航状态
 *   - 例如：用户Tab 进入 UserDetail → 切到商城Tab → 切回用户Tab，UserDetail 仍在栈顶
 *
 * 3 个 Tab：
 *   - Tab 0：用户列表（详情/编辑/画廊入口）
 *   - Tab 1：商城（商品列表 → 结算流程）
 *   - Tab 2：关于页
 *
 * @param onUserClick 点击用户卡片 → push UserDetail
 * @param onEditClick 点击编辑按钮 → push EditProfile
 * @param onGalleryClick 点击画廊按钮 → push UserGallery（Shared Element 演示）
 * @param onCheckoutClick 开始结算 → push GoodsMall，携带已选商品名称和价格
 * @param deletedUserChannel 接收来自 UserDetailScreen 的删除结果
 * @param selectedTab 当前选中的 Tab 索引（外部状态，支持多返回栈）
 * @param onTabChange Tab 切换回调
 * @param tabBackStacks 所有 Tab 的 backStack 列表，用于显示各 Tab 栈深度
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onUserClick: (Int) -> Unit,
    onEditClick: (Int, String) -> Unit,
    onGalleryClick: (Int, String) -> Unit,
    onCheckoutClick: (String, Double) -> Unit,
    deletedUserChannel: Channel<Int>,
    updatedUserChannel: Channel<Pair<Int, String>>,
    selectedTab: Int = 0,
    onTabChange: (Int) -> Unit = {},
    tabBackStacks: List<SnapshotStateList<String>> = emptyList(),
    modifier: Modifier = Modifier
) {
    val viewModel: MainViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        deletedUserChannel.receiveAsFlow().collect { userId ->
            viewModel.dispatch(MainViewModel.Action.RemoveUser(userId))
        }
    }

    LaunchedEffect(Unit) {
        updatedUserChannel.receiveAsFlow().collect { (userId, newName) ->
            viewModel.dispatch(MainViewModel.Action.UpdateUser(userId, newName))
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Compose Navigation3 Demo") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            // ── 多返回栈指示器：每个 Tab 图标上显示当前栈深度 ──
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabChange(0) },
                    icon = {
                        BadgedBox(
                            badge = {
                                val depth = tabBackStacks.getOrNull(0)?.size ?: 1
                                if (depth > 1) {
                                    Badge { Text("$depth") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.People, "用户")
                        }
                    },
                    label = { Text("用户") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabChange(1) },
                    icon = {
                        BadgedBox(
                            badge = {
                                val depth = tabBackStacks.getOrNull(1)?.size ?: 1
                                if (depth > 1) {
                                    Badge { Text("$depth") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Store, "商城")
                        }
                    },
                    label = { Text("商城") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { onTabChange(2) },
                    icon = { Icon(Icons.Default.Info, "关于") },
                    label = { Text("关于") }
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> UserListTab(
                state = state,
                onLoadUsers = { viewModel.dispatch(MainViewModel.Action.LoadUsers) },
                onUserClick = onUserClick,
                onEditClick = onEditClick,
                onGalleryClick = onGalleryClick,
                contentPadding = innerPadding
            )
            1 -> MallTab(
                onCheckoutClick = onCheckoutClick,
                contentPadding = innerPadding
            )
            2 -> AboutScreen(
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  Tab 0：用户列表
// ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun UserListTab(
    state: MainViewModel.MainState,
    onLoadUsers: () -> Unit,
    onUserClick: (Int) -> Unit,
    onEditClick: (Int, String) -> Unit,
    onGalleryClick: (Int, String) -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(onClick = onLoadUsers, modifier = Modifier.fillMaxWidth()) {
            Text("获取用户列表")
        }

        val errorMessage = state.error

        when {
            state.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Text("加载中...", modifier = Modifier.padding(top = 12.dp), color = Color.Gray)
                    }
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("加载失败", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Red)
                        Text(errorMessage, fontSize = 14.sp, color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp))
                        Button(onClick = onLoadUsers, modifier = Modifier.padding(top = 16.dp)) {
                            Text("重试")
                        }
                    }
                }
            }

            state.users.isNotEmpty() -> {
                Text(
                    text = "共 ${state.users.size} 位用户，点击查看详情 / 画廊 / 编辑",
                    fontSize = 14.sp, color = Color.Gray, modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    //增加key后可以提高性能，避免不必要的重组
                    items(state.users, key = { it.id }) { user ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserCard(
                                user = user,
                                onClick = { onUserClick(user.id) },
                                modifier = Modifier.weight(1f)
                            )

                            // ── 画廊按钮（Shared Element Transition 演示入口） ──
                            IconButton(
                                onClick = { onGalleryClick(user.id, user.name) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = "头像画廊",
                                    tint = Color(0xFF7C4DFF),
                                    modifier = Modifier.size(22.dp)
                                )
                            }

                            // ── 编辑按钮（返回拦截演示入口） ──
                            IconButton(
                                onClick = { onEditClick(user.id, user.name) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "编辑资料",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }
            }

            else -> {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "点击上方按钮获取用户列表",
                        fontSize = 16.sp, color = Color.Gray, textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  Tab 1：商城（商品列表 → 结算流程嵌套导航入口）
// ──────────────────────────────────────────────────────────────────────────────────

/** 商城商品数据 */
private data class MallProduct(
    val id: Int,
    val name: String,
    val price: Double,
    val desc: String,
    val emoji: String = "🛒"
)

/** Mock 商品列表 */
private val mockProducts = listOf(
    MallProduct(1, "无线蓝牙耳机 Pro", 299.00, "主动降噪 · 30h续航 · HiFi音质", "🎧"),
    MallProduct(2, "轻薄笔记本电脑", 5999.00, "14英寸 2.8K · i7-1360P · 16G+512G", "💻"),
    MallProduct(3, "智能手表 Ultra", 1299.00, "血氧监测 · GPS · 防水100m", "⌚"),
    MallProduct(4, "机械键盘 RGB", 459.00, "Cherry轴 · 热插拔 · PBT键帽", "⌨️"),
    MallProduct(5, "便携充电宝 20000mAh", 149.00, "65W快充 · 双口输出 · 数显", "🔋"),
    MallProduct(6, "运动跑鞋 Air", 699.00, "超轻透气 · 缓震回弹 · 防滑大底", "👟"),
)

@Composable
private fun MallTab(
    onCheckoutClick: (String, Double) -> Unit,
    contentPadding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        // ── 标题 ──
        Text(
            text = "热门商品",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        // ── 商品网格 ──
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mockProducts, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    onBuyClick = { onCheckoutClick(product.name, product.price) }
                )
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ProductCard(
    product: MallProduct,
    onBuyClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // ── 商品图片占位 ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center
            ) {
                Text(product.emoji, fontSize = 40.sp)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── 商品名称 ──
            Text(
                text = product.name,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // ── 描述 ──
            Text(
                text = product.desc,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ── 价格 + 购买按钮 ──
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "¥${"%.2f".format(product.price)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE53935)
                )
                Button(
                    onClick = onBuyClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF6F00)
                    ),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text("立即购买", fontSize = 12.sp, color = Color.White)
                }
            }
        }
    }
}

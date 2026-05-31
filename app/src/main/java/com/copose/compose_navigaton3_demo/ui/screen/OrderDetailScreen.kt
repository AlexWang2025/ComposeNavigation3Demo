package com.copose.compose_navigaton3_demo.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.copose.compose_navigaton3_demo.model.OrderBean
import com.copose.compose_navigaton3_demo.ui.component.DetailRow
import com.copose.compose_navigaton3_demo.ui.component.ErrorPlaceholder
import com.copose.compose_navigaton3_demo.viewmodel.OrderDetailViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 订单详情页（MVI + 类型安全路由）
 *
 * 路由携带类型安全的 OrderBean 对象（非可空），
 * Navigation 3 自动完成 OrderBean → OrderItem 整体嵌套序列化/反序列化，
 * 无需手动 JSON → Base64 编码。
 *
 * @param order 来自类型安全路由的订单对象（非可空）
 * @param onBack 返回回调
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    modifier: Modifier = Modifier,
    order: OrderBean,
    onBack: () -> Unit
) {
    val viewModel: OrderDetailViewModel = hiltViewModel()

    LaunchedEffect(order.orderId) {
        viewModel.dispatch(OrderDetailViewModel.Action.InitOrder(order))
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("订单详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
        val currentOrder = state.order
        val currentError = state.error

        when {
            currentOrder != null -> {
                OrderDetailContent(
                    order = currentOrder,
                    onMarkPaid = { viewModel.dispatch(OrderDetailViewModel.Action.MarkAsPaid) },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            currentError != null -> {
                ErrorPlaceholder(
                    message = currentError,
                    onBack = onBack,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

/** 订单详情内容：支付状态、基本信息、商品明细、金额汇总 */
@Composable
private fun OrderDetailContent(
    order: OrderBean,
    onMarkPaid: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = rememberDateFormat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 支付状态标签
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "订单 #${order.orderId}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (order.isPaid) "✅ 已支付" else "⏳ 待支付",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (order.isPaid) Color(0xFF4CAF50) else Color(0xFFFF9800)
            )
        }

        // 基本信息卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle("基本信息")
                Spacer(modifier = Modifier.height(8.dp))
                DetailRow("订单编号", order.orderId)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                DetailRow("下单用户", "${order.userName} (ID: ${order.userId})")
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                DetailRow("创建时间", dateFormat.format(Date(order.createTime)))
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                DetailRow("优惠券", order.couponCode ?: "未使用")
            }
        }

        // 商品明细卡片
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                SectionTitle("商品明细 (${order.items.size} 件)")
                Spacer(modifier = Modifier.height(8.dp))

                // 表头
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text("商品名称", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                    Text("单价", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("数量", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("小计", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))

                // 商品行
                order.items.forEach { item ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(item.productName, modifier = Modifier.weight(2f), fontSize = 14.sp)
                        Text("¥${item.unitPrice}", modifier = Modifier.weight(1f), fontSize = 14.sp)
                        Text("x${item.quantity}", modifier = Modifier.weight(1f), fontSize = 14.sp)
                        Text(
                            "¥${"%.2f".format(item.unitPrice * item.quantity)}",
                            modifier = Modifier.weight(1f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 金额汇总
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("订单总额", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    "¥${"%.2f".format(order.totalAmount)}",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // 操作按钮
        if (!order.isPaid) {
            Button(
                onClick = onMarkPaid,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("模拟支付", fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun rememberDateFormat(): SimpleDateFormat = remember {
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
}

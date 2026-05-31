package com.copose.compose_navigaton3_demo.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.copose.compose_navigaton3_demo.model.OrderBean
import com.copose.compose_navigaton3_demo.model.OrderItem

/**
 * 订单列表 Tab 页（底部导航第二个 Tab）
 *
 * 使用硬编码的模拟订单数据，展示订单卡片列表。
 * 实际项目中此类 Tab 通常有自己的 ViewModel 和数据源。
 */
@Composable
fun OrdersScreen(modifier: Modifier = Modifier) {
    val mockOrders = rememberMockOrders()

    if (mockOrders.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("暂无订单记录", fontSize = 16.sp, color = Color.Gray)
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(mockOrders, key = { it.orderId }) { order ->
            OrderCard(order)
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

/** 模拟订单数据 */
@Composable
private fun rememberMockOrders(): List<OrderBean> {
    return listOf(
        OrderBean(
            orderId = "ORD-20240501-001",
            userId = 1,
            userName = "张三",
            totalAmount = 299.90,
            isPaid = true,
            items = listOf(
                OrderItem("精选商品A", 2, 99.90),
                OrderItem("精选商品B", 1, 100.10)
            ),
            couponCode = "NEW_USER_10",
            createTime = System.currentTimeMillis() - 86_400_000
        ),
        OrderBean(
            orderId = "ORD-20240502-002",
            userId = 2,
            userName = "李四",
            totalAmount = 159.50,
            isPaid = false,
            items = listOf(
                OrderItem("日用百货C", 3, 53.17)
            ),
            createTime = System.currentTimeMillis() - 172_800_000
        ),
        OrderBean(
            orderId = "ORD-20240503-003",
            userId = 3,
            userName = "王五",
            totalAmount = 1280.00,
            isPaid = true,
            items = listOf(
                OrderItem("电子产品X", 1, 999.00),
                OrderItem("配件Y", 2, 140.50)
            ),
            couponCode = "VIP_50",
            createTime = System.currentTimeMillis() - 259_200_000
        ),
        OrderBean(
            orderId = "ORD-20240504-004",
            userId = 1,
            userName = "张三",
            totalAmount = 45.00,
            isPaid = true,
            items = listOf(
                OrderItem("零食礼包", 5, 9.00)
            ),
            createTime = System.currentTimeMillis() - 345_600_000
        )
    )
}

/** 订单卡片 */
@Composable
private fun OrderCard(order: OrderBean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "订单 #${order.orderId.takeLast(3)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (order.isPaid) "已支付" else "待支付",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (order.isPaid) Color(0xFF4CAF50) else Color(0xFFFF9800)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("用户: ${order.userName}", fontSize = 14.sp, color = Color.Gray)
                Text(
                    "¥${"%.2f".format(order.totalAmount)}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

package com.copose.compose_navigaton3_demo.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.copose.compose_navigaton3_demo.ui.component.DetailRow

/**
 * 商城结算页 — 演示 Navigation 3 的【嵌套导航】
 *
 * 单一路由入口，内部管理 3 步子导航：
 *   ① 确认商品  →  ② 选择地址  →  ③ 确认支付
 *
 * 子步骤切换仅改变内部 currentStep 状态（rememberSaveable），
 * 不占用全局 backStack。这是"页面内导航"的标准模式。
 *
 * 商品数据由 AppRoute.GoodsMall 通过 kotlinx.serialization 携带，
 * 实现商城选购→结算全链路数据闭环。
 *
 * Navigation 3 中更复杂的嵌套（如注册流程 5 步跨多个 Screen）
 * 可通过独立子 backStack + 嵌套 NavDisplay 实现，此处为入门演示。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MallScreen(
    productName: String,
    productPrice: Double,
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    var selectedAddressIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedPayment by rememberSaveable { mutableIntStateOf(0) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val paymentMethods = remember {
        listOf("微信支付", "支付宝", "银行卡支付", "货到付款")
    }

    val stepLabels = listOf("确认商品", "选择地址", "确认支付")

    // ── 成功弹窗 ──
    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { },
            icon = {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(48.dp)
                )
            },
            title = { Text("下单成功！") },
            text = {
                Text("您的订单已提交，我们将尽快为您配送。")
            },
            confirmButton = {
                TextButton(onClick = {
                    showSuccessDialog = false
                    onBack()
                }) {
                    Text("返回商城")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("商城结算") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        bottomBar = {
            MallCheckoutBottomBar(
                currentStep = currentStep,
                totalSteps = 3,
                onPrev = {
                    if (currentStep > 0) currentStep--
                },
                onNext = {
                    if (currentStep < 2) currentStep++
                    else showSuccessDialog = true
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // ── 步骤指示器 ──
            StepIndicator(
                steps = stepLabels,
                currentStep = currentStep,
                modifier = Modifier.padding(16.dp)
            )

            // ── 步骤内容 ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (currentStep) {
                    0 -> StepCartReview(productName = productName, productPrice = productPrice)
                    1 -> StepAddress(
                        selectedIndex = selectedAddressIndex,
                        onSelect = { selectedAddressIndex = it }
                    )
                    2 -> StepPayment(
                        productPrice = productPrice,
                        selectedPayment = selectedPayment,
                        paymentMethods = paymentMethods,
                        onPaymentChange = { selectedPayment = it }
                    )
                }
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  底部导航栏
// ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun MallCheckoutBottomBar(
    currentStep: Int,
    totalSteps: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ── 上一步 ──
        if (currentStep > 0) {
            Button(onClick = onPrev) {
                Text("上一步")
            }
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }

        // ── 步骤进度 ──
        Text(
            text = "${currentStep + 1} / $totalSteps",
            fontSize = 14.sp,
            color = Color.Gray
        )

        // ── 下一步 / 提交 ──
        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (currentStep == totalSteps - 1)
                    Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary
            )
        ) {
            Text(if (currentStep == totalSteps - 1) "提交订单" else "下一步")
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  步骤指示器
// ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepIndicator(
    steps: List<String>,
    currentStep: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val isActive = index <= currentStep
            val isCurrent = index == currentStep

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                // ── 圆形指示点 ──
                Box(
                    modifier = Modifier
                        .size(if (isCurrent) 32.dp else 28.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isCurrent -> Color(0xFFFF6F00)
                                isActive -> Color(0xFF4CAF50)
                                else -> Color(0xFFE0E0E0)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${index + 1}",
                        color = if (isActive) Color.White else Color.Gray,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = if (isCurrent) Color(0xFFFF6F00) else Color.Gray,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                )
            }

            // ── 连接线 ──
            if (index < steps.lastIndex) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .height(2.dp)
                        .weight(1f)
                        .background(
                            if (index < currentStep) Color(0xFF4CAF50)
                            else Color(0xFFE0E0E0)
                        )
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  步骤 1：确认商品
// ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepCartReview(
    productName: String,
    productPrice: Double
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
    ) {
        Text("确认订单商品", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(
            "请确认以下商品信息", fontSize = 14.sp, color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(productName, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                    Text("¥${"%.2f".format(productPrice)} × 1",
                        fontSize = 13.sp, color = Color.Gray)
                }
                Text("¥${"%.2f".format(productPrice)}",
                    fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("合计", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("¥${"%.2f".format(productPrice)}", fontSize = 20.sp,
                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  步骤 2：选择地址
// ──────────────────────────────────────────────────────────────────────────────────

private data class Address(
    val name: String,
    val phone: String,
    val detail: String
)

private val mockAddresses = listOf(
    Address("张三", "138****1234", "广东省深圳市南山区科技园路1号 腾讯大厦"),
    Address("张三", "138****1234", "北京市海淀区中关村大街1号 理想国际大厦"),
    Address("张三", "138****1234", "上海市浦东新区张江高科技园区碧波路690号"),
)

@Composable
private fun StepAddress(
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("选择收货地址", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(
            "请选择配送地址", fontSize = 14.sp, color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        mockAddresses.forEachIndexed { index, address ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable { onSelect(index) },
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (index == selectedIndex)
                        Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (index == selectedIndex)
                            Color(0xFFFF6F00) else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row {
                            Text(address.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(address.phone, fontSize = 13.sp, color = Color.Gray)
                        }
                        Text(address.detail, fontSize = 13.sp, color = Color.Gray,
                            modifier = Modifier.padding(top = 2.dp))
                    }
                    if (index == selectedIndex) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFFFF6F00),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // ── 添加新地址 ──
        Button(
            onClick = { },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFF5F5F5),
                contentColor = Color.Gray
            )
        ) {
            Text("+ 添加新地址")
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────────
//  步骤 3：确认支付
// ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepPayment(
    productPrice: Double,
    selectedPayment: Int,
    paymentMethods: List<String>,
    onPaymentChange: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("确认支付", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(
            "选择支付方式并确认订单", fontSize = 14.sp, color = Color.Gray,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        // ── 支付方式 ──
        Text("支付方式", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        paymentMethods.forEachIndexed { index, method ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clickable { onPaymentChange(index) },
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (index == selectedPayment)
                        Color(0xFFFFF3E0) else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        method,
                        fontSize = 14.sp,
                        fontWeight = if (index == selectedPayment)
                            FontWeight.Bold else FontWeight.Normal
                    )
                    if (index == selectedPayment) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFFFF6F00),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(12.dp))

        // ── 订单金额明细 ──
        Text("订单金额明细", fontWeight = FontWeight.Bold, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                DetailRow("商品金额", "¥${"%.2f".format(productPrice)}")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                DetailRow("配送费", "¥0.00")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("实付金额", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("¥${"%.2f".format(productPrice)}", fontWeight = FontWeight.Bold, fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

package com.copose.compose_navigaton3_demo.model

import kotlinx.serialization.Serializable

/** 订单商品条目 */
@Serializable
data class OrderItem(
    val productName: String,
    val quantity: Int,
    val unitPrice: Double
)

/**
 * 订单对象
 *
 * 通过 kotlinx.serialization 实现 JSON 序列化，支持 Navigation 3 对象传参。
 */
@Serializable
data class OrderBean(
    val orderId: String,
    val userId: Int,
    val userName: String,
    val totalAmount: Double,
    val isPaid: Boolean = false,
    val items: List<OrderItem> = emptyList(),
    val couponCode: String? = null,
    val createTime: Long = System.currentTimeMillis()
)

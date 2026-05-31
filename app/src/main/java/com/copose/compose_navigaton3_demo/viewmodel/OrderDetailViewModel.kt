package com.copose.compose_navigaton3_demo.viewmodel

import androidx.lifecycle.ViewModel
import com.copose.compose_navigaton3_demo.model.OrderBean
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * 订单详情页 ViewModel（MVI）
 *
 * 订单对象通过 Action.InitOrder 传入，支付操作通过 Action.MarkAsPaid 触发。
 * 目标页直接使用传递的完整对象，无需二次查询。
 */
@HiltViewModel
class OrderDetailViewModel @Inject constructor() : ViewModel() {

    // ── State ──

    data class OrderDetailState(
        val order: OrderBean? = null,
        val error: String? = null
    )

    private val _state = MutableStateFlow(OrderDetailState())
    val state: StateFlow<OrderDetailState> = _state.asStateFlow()

    // ── Action ──

    sealed interface Action {
        /** 初始化订单数据 */
        data class InitOrder(val order: OrderBean) : Action
        /** 标记订单为已支付 */
        data object MarkAsPaid : Action
    }

    // ── dispatch ──

    fun dispatch(action: Action) {
        when (action) {
            is Action.InitOrder -> initOrder(action.order)
            is Action.MarkAsPaid -> markAsPaid()
        }
    }

    private fun initOrder(order: OrderBean) {
        _state.update { it.copy(order = order, error = null) }
    }

    private fun markAsPaid() {
        _state.update { current ->
            val order = current.order ?: return@update current
            current.copy(order = order.copy(isPaid = true))
        }
    }
}

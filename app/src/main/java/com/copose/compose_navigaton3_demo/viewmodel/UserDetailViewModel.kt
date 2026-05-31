package com.copose.compose_navigaton3_demo.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.copose.compose_navigaton3_demo.data.UserRepository
import com.copose.compose_navigaton3_demo.model.UserBean
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 用户详情页 ViewModel（MVI）
 *
 * 由 Screen 的 LaunchedEffect 发送 Action.LoadUser(userId)，
 * ViewModel 通过 dispatch() 处理并更新 State。
 */
@HiltViewModel
class UserDetailViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    // ── State ──

    data class UserDetailState(
        val isLoading: Boolean = false,
        val user: UserBean? = null,
        val notFoundMessage: String? = null
    )

    private val _state = MutableStateFlow(UserDetailState())
    val state: StateFlow<UserDetailState> = _state.asStateFlow()

    // ── Action ──

    sealed interface Action {
        /** 加载指定用户详情 */
        data class LoadUser(val userId: Int) : Action
    }

    // ── dispatch ──

    fun dispatch(action: Action) {
        when (action) {
            is Action.LoadUser -> loadUser(action.userId)
        }
    }

    private fun loadUser(userId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, notFoundMessage = null) }
            val user = userRepository.getUserById(userId)
            _state.update {
                if (user != null) {
                    it.copy(isLoading = false, user = user)
                } else {
                    it.copy(isLoading = false, notFoundMessage = "未找到 ID 为 $userId 的用户")
                }
            }
        }
    }
}

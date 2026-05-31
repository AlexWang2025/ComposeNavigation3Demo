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
 * 主页面 ViewModel（MVI）
 *
 * State：不可变 data class，描述完整的 UI 状态。
 * Action：sealed interface，汇聚所有用户意图。
 * dispatch()：单一入口，处理 Action 并更新 State。
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    // ── State ──

    data class MainState(
        val isLoading: Boolean = false,
        val users: List<UserBean> = emptyList(),
        val error: String? = null
    )

    private val _state = MutableStateFlow(MainState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    // ── Action ──

    sealed interface Action {
        /** 加载用户列表 */
        data object LoadUsers : Action

        /** 从列表中移除指定用户（删除后结果回传） */
        data class RemoveUser(val userId: Int) : Action

        /**
         * 更新用户名称（编辑保存后结果回传）
         *
         * 与 RemoveUser 类似，通过 Channel 从 EditProfileScreen 回传至首页，
         * ViewModel 收到后同步修改本地缓存 + State 中的用户数据，
         * 确保首页列表立即反映编辑结果。
         */
        data class UpdateUser(val userId: Int, val newName: String) : Action
    }

    // ── dispatch ──

    fun dispatch(action: Action) {
        when (action) {
            is Action.LoadUsers -> loadUsers()
            is Action.RemoveUser -> removeUser(action.userId)
            is Action.UpdateUser -> updateUser(action.userId, action.newName)
        }
    }

    private fun loadUsers() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val users = userRepository.getUsers()
                _state.update { it.copy(isLoading = false, users = users) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message ?: "未知错误") }
            }
        }
    }

    private fun removeUser(userId: Int) {
        _state.update { current ->
            current.copy(users = current.users.filter { it.id != userId })
        }
    }

    /**
     * 更新用户名称：先调用 Repository 更新缓存，
     * 再刷新 State 中的用户列表以触发 UI 重组
     */
    private fun updateUser(userId: Int, newName: String) {
        userRepository.updateUserName(userId, newName)
        _state.update { current ->
            current.copy(
                users = current.users.map { user ->
                    if (user.id == userId) user.copy(name = newName) else user
                }
            )
        }
    }
}

package com.copose.compose_navigaton3_demo.data

import com.copose.compose_navigaton3_demo.model.UserBean
import kotlinx.coroutines.delay
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户数据仓库（模拟数据源）
 *
 * @Singleton + @Inject constructor 使 Hilt 管理其生命周期，
 * ViewModel 通过构造函数注入即可获取实例。
 */
@Singleton
class UserRepository @Inject constructor() {

    private var cachedUsers: List<UserBean> = emptyList()

    /** 获取用户列表（模拟网络延迟） */
    suspend fun getUsers(): List<UserBean> {
        delay(2000)
        val users = listOf(
            UserBean(id = 1, name = "张三", age = 28),
            UserBean(id = 2, name = "李四", age = 25),
            UserBean(id = 3, name = "王五", age = 30),
            UserBean(id = 4, name = "赵六", age = 22),
            UserBean(id = 5, name = "孙七", age = 35),
        )
        cachedUsers = users
        return users
    }

    /** 根据 ID 从缓存中获取用户 */
    fun getUserById(id: Int): UserBean? = cachedUsers.find { it.id == id }

    /** 获取已缓存的用户列表 */
    fun getCachedUsers(): List<UserBean> = cachedUsers

    /**
     * 更新用户名称（模拟 PUT 接口）
     *
     * 生产环境中这里会是 Retrofit 网络请求，
     * 当前通过更新内存缓存实现闭环。
     *
     * @return 更新后的用户，如果用户不存在返回 null
     */
    fun updateUserName(userId: Int, newName: String): UserBean? {
        val index = cachedUsers.indexOfFirst { it.id == userId }
        if (index == -1) return null
        val updated = cachedUsers[index].copy(name = newName)
        cachedUsers = cachedUsers.toMutableList().apply { this[index] = updated }
        return updated
    }
}

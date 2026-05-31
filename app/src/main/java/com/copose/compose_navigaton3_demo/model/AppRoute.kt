package com.copose.compose_navigaton3_demo.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * 类型安全路由定义 — Navigation 3 核心卖点
 *
 * 用 @Serializable sealed interface 定义路由，路径即是类，参数即是属性。
 * KSP 编译期生成序列化器，彻底消除字符串拼接带来的类型不安全问题。
 *
 * 使用：
 *   val key = AppRoute.UserDetail(userId = 3).toKey()          // 路由 → String
 *   val route = key.toRoute()                                    // String → 类型化路由
 *
 * 对比旧方案（已废弃）：
 *   "UserDetailScreen/3"   → 手动拼接/解析，容易拼错
 *   UserDetail(userId = 3) → 编译期校验，IDE 自动补全
 */
@Serializable
sealed interface AppRoute {

    /** 首页（含底部导航：用户 / 商城 / 关于） */
    @Serializable
    data object Home : AppRoute

    /** 用户详情页，参数 userId 由路由自动携带 */
    @Serializable
    data class UserDetail(val userId: Int) : AppRoute

    /**
     * 订单详情页，参数 OrderBean 由路由自动序列化/反序列化
     *
     * Navigation 3 的 @Serializable 路由原生支持复杂嵌套对象传参，
     * OrderBean → OrderItem 整棵树都会被自动序列化。
     */
    @Serializable
    data class OrderDetail(val order: OrderBean) : AppRoute

    /**
     * 编辑资料页 — 演示【返回拦截】
     *
     * 当表单有未保存修改时，按返回键会弹出"放弃修改？"确认对话框。
     * 实现方式：BackHandler + isDirty 状态 + AlertDialog。
     */
    @Serializable
    data class EditProfile(val userId: Int, val currentName: String) : AppRoute

    /**
     * 商城结算 — 演示【嵌套导航】
     *
     * 对应 MallScreen，单一路由入口，内部管理 3 步子导航：
     *   ① 确认商品 → ② 选择地址 → ③ 确认支付
     * 子步骤之间可前进/后退，最终"提交订单"后退出整个流程。
     * 不占用全局 backStack，子步骤切换仅改变内部状态。
     *
     * 商品数据由 GoodsMall 路由通过 kotlinx.serialization 携带，
     * 实现商城选购→结算全链路数据闭环。
     * 全程在"商城"Tab 内流转，保证交互连贯性。
     */
    @Serializable
    data class GoodsMall(
        val productName: String,
        val productPrice: Double
    ) : AppRoute

    /**
     * 用户头像画廊 — 演示【Shared Element Transition + AnimatedContent 深度定制】
     *
     * 9 张模拟头像网格 → 点击任意一张 → scale + slide + fade 过渡到全屏大图。
     * 使用 AnimatedContent + SizeTransform 模拟 SharedElement 效果。
     */
    @Serializable
    data class UserGallery(val userId: Int, val userName: String) : AppRoute

    companion object {
        private val routeJson = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            prettyPrint = false
        }

        /** 路由对象 → backStack key */
        fun AppRoute.toKey(): String = routeJson.encodeToString(serializer(), this)

        /** backStack key → 路由对象 */
        fun String.toRoute(): AppRoute = routeJson.decodeFromString(serializer(), this)

        /**
         * Deep Link 解析：从 URI 字符串转为 AppRoute
         *
         * 支持的链接格式：
         *   nav3demo://home              → AppRoute.Home
         *   nav3demo://user/{userId}     → AppRoute.UserDetail
         *   nav3demo://edit/{userId}/{name} → AppRoute.EditProfile
         *
         * @return 解析成功返回对应路由，失败返回 null
         */
        fun fromDeepLink(uriString: String): AppRoute? {
            return try {
                val uri = java.net.URI(uriString)
                if (uri.scheme != "nav3demo") return null

                val segments = (uri.host ?: "") + (uri.path ?: "")
                when {
                    segments == "home" -> Home
                    segments.startsWith("user/") -> {
                        val userId = segments.removePrefix("user/").trim('/').toIntOrNull()
                        userId?.let { UserDetail(it) }
                    }
                    segments.startsWith("edit/") -> {
                        val parts = segments.removePrefix("edit/").trim('/').split("/")
                        val uid = parts.getOrNull(0)?.toIntOrNull() ?: return null
                        val name = parts.getOrNull(1)?.replace("%20", " ") ?: ""
                        EditProfile(uid, name)
                    }
                    else -> null
                }
            } catch (_: Exception) {
                null
            }
        }
    }
}

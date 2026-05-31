# Compose Navigation 3 Demo

[![Kotlin](https://img.shields.io/badge/Kotlin-2.3.0-blue.svg?logo=kotlin)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Compose-2026.05.01-green.svg?logo=jetpackcompose)](https://developer.android.com/jetpack/compose)
[![Navigation 3](https://img.shields.io/badge/Navigation%203-1.1.2-purple.svg?logo=android)](https://developer.android.com/jetpack/navigation3)
[![License](https://img.shields.io/badge/License-MIT-orange.svg)](/LICENSE)

一个**生产级**的 Android 示例项目，全方位展示 [Jetpack Navigation 3](https://developer.android.com/jetpack/navigation3) 的类型安全路由、多返回栈、嵌套导航、Deep Link 等核心特性，结合 MVI 架构 + Hilt 依赖注入 + Compose UI，是 Android 开发者学习 Navigation 3 的最佳实践参考。

---

## 📱 截图概览

| 用户 Tab | 商城 Tab | 关于 Tab |
| :---: | :---: | :---: |
| 用户列表 / 详情 / 编辑 / 画廊 | 商品列表 → 商城结算（3 步流程） | 功能特性清单 |
<img width="323" height="648" alt="image" src="https://github.com/user-attachments/assets/c5e3ba04-bbc1-4dd2-8926-d7d4b97287ea" />
<img width="317" height="653" alt="image" src="https://github.com/user-attachments/assets/f9af6efa-2a7e-4ffc-ad05-6c39a7587b85" />
<img width="319" height="649" alt="image" src="https://github.com/user-attachments/assets/df3af699-4662-4d88-a7c1-c66e7a8ccf84" />
<img width="316" height="644" alt="image" src="https://github.com/user-attachments/assets/34f5a6f0-97fd-46ec-b575-176c07b2fbb2" />
<img width="311" height="650" alt="image" src="https://github.com/user-attachments/assets/d712f449-397e-4a22-bc97-8809a0007be3" />
<img width="315" height="642" alt="image" src="https://github.com/user-attachments/assets/acf2673d-f9f6-473f-ac71-80bd2c1caf9f" />
<img width="306" height="642" alt="image" src="https://github.com/user-attachments/assets/803d811e-645e-45f4-8379-6c26b9236d97" />
<img width="311" height="644" alt="image" src="https://github.com/user-attachments/assets/386fdeee-1673-415e-a5a1-3853bfecf69c" />
<img width="315" height="642" alt="image" src="https://github.com/user-attachments/assets/c22f151b-f638-4432-a6b8-3686952fb66e" />
<img width="317" height="639" alt="image" src="https://github.com/user-attachments/assets/1c91f6ba-c8a9-48bc-8ca9-f85d581386ef" />

---

## ✨ 核心特性

### 1. 类型安全路由 (Type-Safe Navigation)

使用 `@Serializable sealed interface AppRoute` 定义所有路由，路径即是类，参数即是属性。KSP 编译期生成序列化器，彻底消除字符串拼接带来的类型不安全问题。

```kotlin
// 旧方案（字符串拼接，容易出错）
"UserDetailScreen/3"

// Navigation 3（编译期校验，IDE 自动补全）
AppRoute.UserDetail(userId = 3)
```

### 2. 多返回栈 (Multi-BackStack)

3 个 Tab 各自拥有独立的 backStack（`tabBackStacks[0/1/2]`），切换 Tab 时不会丢失之前的导航状态。例如：用户 Tab 进入 UserDetail → 切到商城 Tab → 切回用户 Tab，UserDetail 仍在栈顶，返回栈互不污染。

### 3. 页面过渡动画

基于 `AnimatedVisibility` + `NavDisplay` 实现统一的页面转场动画（slide + fade），动画参数可灵活定制。

### 4. 页面结果回传

使用 Kotlin `Channel`（CONFLATED 模式）实现跨页面数据回传，例如 UserDetailScreen 删除用户后自动回到首页并移除对应列表项，编辑资料保存后首页列表实时刷新。

### 5. 返回拦截 (BackHandler)

`EditProfileScreen` 演示脏表单防误返回：当表单内容已修改时，按系统返回键或工具栏返回按钮会弹出"放弃修改？"确认对话框，确认后才真正退出。

### 6. Deep Link 深度链接

支持 `nav3demo://` 自定义 scheme 解析，可通过外部链接直接跳转到 Home / UserDetail / EditProfile 等页面，解析失败自动降级，不崩溃。

### 7. 商城结算嵌套导航

`MallScreen` 是单一路由入口，内部管理 3 步子导航（确认商品 → 选择地址 → 确认支付），子步骤切换仅改变内部 `rememberSaveable` 状态，不占用全局 backStack。商品数据由 `AppRoute.GoodsMall` 通过 kotlinx.serialization 自动携带，实现选购→结算全链路数据闭环。

### 8. Shared Element Transition

`UserGalleryScreen` 使用 `AnimatedContent` + `scaleIn/scaleOut` + `slideInHorizontally/slideOutHorizontally` + `fade` + `SizeTransform` 组合深度定制，从小网格缩略图平滑过渡到全屏大图，视觉上非常接近真实的 SharedElement 效果。

### 9. 复杂对象传参

`OrderBean` 包含嵌套的 `List<OrderItem>` 等字段，Navigation 3 通过 kotlinx.serialization 自动完成整棵对象树的序列化/反序列化，无需手动 JSON → Base64 编码。

### 10. MVI 架构 + Hilt 依赖注入

所有页面采用 MVI（Model-View-Intent）模式：不可变的 `State` data class + 密封的 `Action` sealed interface + 单一入口 `dispatch()` 方法，状态流转可预测，易于测试和维护。Hilt 管理 ViewModel 和 Repository 的生命周期。

---

## 🏗️ 技术栈

| 类别 | 技术 | 版本 |
|------|------|------|
| 语言 | Kotlin | 2.3.0 |
| UI | Jetpack Compose (Material 3) | 2026.05.01 |
| 导航 | Jetpack Navigation 3 | 1.1.2 |
| 序列化 | Kotlinx Serialization | 1.11.0 |
| DI | Hilt | 2.58 |
| 构建 | AGP + KSP | 8.13.0 / 2.3.9 |
| 架构 | MVI (Action → State → UI) | — |

---

## 📁 项目结构

```
app/src/main/java/com/copose/compose_navigaton3_demo/
├── MainActivity.kt              # 应用入口，Navigation 3 路由总控
├── MyApplication.kt             # Hilt 应用入口
├── di/
│   └── AppModule.kt             # Hilt 依赖注入模块
├── data/
│   └── UserRepository.kt        # 用户数据仓库（模拟数据源）
├── model/
│   ├── AppRoute.kt              # 类型安全路由定义（核心）
│   ├── OrderBean.kt             # 订单模型（含嵌套 OrderItem）
│   └── UserBean.kt              # 用户模型
├── viewmodel/
│   ├── MainViewModel.kt         # 首页 ViewModel（用户列表 CRUD）
│   ├── OrderDetailViewModel.kt  # 订单详情 ViewModel
│   └── UserDetailViewModel.kt   # 用户详情 ViewModel
└── ui/
    ├── component/
    │   ├── ErrorPlaceholder.kt  # 详情行 + 错误占位组件
    │   └── UserCard.kt          # 用户卡片组件
    ├── screen/
    │   ├── MainScreen.kt        # 首页（3 Tab + 底部导航）
    │   ├── MallScreen.kt        # 商城结算（3 步嵌套导航）
    │   ├── UserDetailScreen.kt  # 用户详情（删除回传）
    │   ├── OrderDetailScreen.kt # 订单详情（复杂对象传参）
    │   ├── EditProfileScreen.kt # 编辑资料（返回拦截）
    │   ├── UserGalleryScreen.kt # 头像画廊（SharedElement 模拟）
    │   ├── OrdersScreen.kt      # 订单列表 Tab 页
    │   └── AboutScreen.kt       # 关于页
    └── theme/
        ├── Color.kt
        ├── Theme.kt
        └── Type.kt
```

---

## 🧭 导航架构

```
tabBackStacks[0] 用户Tab  ├── Home → UserDetail → EditProfile → UserGallery
tabBackStacks[1] 商城Tab  ├── Home → GoodsMall（内部 3 步子导航）
tabBackStacks[2] 关于Tab  └── Home（单一页）
```

- 每个 Tab 的 backStack 完全独立，切换 Tab 时各自栈保留不动
- 底部导航栏的 Badge 数字实时显示当前 Tab 的栈深度
- 所有页面通过 `AnimatedVisibility` 实现统一的 slide+fade 转场动画

---

## 🔍 功能模块详解

### 📋 用户 Tab

**用户列表** → 点击"获取用户列表"按钮从 Repository 加载模拟数据（模拟 2s 网络延迟），展示加载中 / 加载失败 / 空状态 / 列表四种 UI 状态。
- 每个用户卡片支持三个操作入口：点击卡片进入详情、🎨 画廊按钮、✏️ 编辑按钮
- 使用 `LazyColumn` + `key` 优化列表渲染性能

**用户详情 (UserDetailScreen)**
- 路由携带类型安全的 `userId`（Int），无需手动解析
- 支持删除用户操作：点击"删除该用户" → 确认对话框 → `Channel` 回传被删除的用户 ID → ViewModel 从 State 中移除 → 首页列表实时刷新

**编辑资料 (EditProfileScreen)**
- 路由携带 `userId` + `currentName`
- `BackHandler` 拦截返回键：当表单已修改（isDirty）时弹出"放弃修改？"确认对话框
- 工具栏返回按钮同样参与拦截逻辑
- 保存修改 → `Channel` 回传 `(userId, newName)` → ViewModel 同步更新 Repository 缓存 + State → 首页列表即时反映更改

**头像画廊 (UserGalleryScreen)**
- 9 色头像网格 → 点击任意一张 → `AnimatedContent` 驱动过渡到全屏大图
- 动画组合：`scaleIn(0.3→1)` + `fadeIn` + `slideInHorizontally`，配合 `SizeTransform` 实现尺寸动画
- 详情模式展示用户信息和技术实现说明

---

### 🛒 商城 Tab

**商品列表 (MallTab)**
- `LazyVerticalGrid` 双列网格展示 6 款 Mock 商品
- 每张商品卡片包含 emoji 占位图、名称、描述、价格和"立即购买"按钮

**商城结算 (MallScreen) ★ 嵌套导航核心**
- 单一路由入口 `AppRoute.GoodsMall(productName, productPrice)`，数据由 kotlinx.serialization 自动携带
- 内部 3 步子导航，由 `rememberSaveable` 的 `currentStep` 状态驱动：

1. **确认商品** — 展示选中商品的名称、单价、数量，底部显示合计金额
2. **选择地址** — 3 个预设收货地址列表，带单选框交互和选中高亮
3. **确认支付** — 4 种支付方式选择（微信/支付宝/银行卡/货到付款），底部订单金额明细汇总
- 底部导航栏支持"上一步/下一步"切换，最后一步"提交订单"后弹出成功弹窗，确认后返回商城
- 子步骤切换**不占用**全局 backStack，仅在页面内部状态变化

---

### 📦 订单详情 (OrderDetailScreen)

- 路由携带完整的 `OrderBean` 对象（含嵌套 `List<OrderItem>`）
- 展示：支付状态标签、基本信息卡片（订单编号/用户/时间/优惠券）、商品明细表（名称/单价/数量/小计）、金额汇总
- 待支付订单支持"模拟支付"按钮 → ViewModel 更新 `isPaid` 状态

---

### ℹ️ 关于 Tab

展示本项目的完整功能特性清单和技术栈说明，分为"已实现特性"和"待扩展特性"两类。

---

## 🚀 快速开始

### 环境要求

- Android Studio Flamingo (2022.2.1) 或更高版本
- JDK 17
- Android SDK 36

### 构建运行

```bash
# 克隆仓库
git clone https://github.com/YOUR_USERNAME/Compose-Navigaton3-Demo.git
cd Compose-Navigaton3-Demo

# 调试构建
./gradlew assembleDebug

# 安装到设备
./gradlew installDebug
```

### Deep Link 测试

通过 adb 命令模拟 Deep Link 跳转：

```bash
# 跳转到首页
adb shell am start -d "nav3demo://home"

# 跳转到用户详情（用户 ID = 3）
adb shell am start -d "nav3demo://user/3"

# 跳转到编辑资料（用户 ID = 1，名称 = 张三）
adb shell am start -d "nav3demo://edit/1/张三"
```

---

## 🎯 学习路径建议

1. **入门**：阅读 `AppRoute.kt` 理解类型安全路由的定义方式
2. **导航**：阅读 `MainActivity.kt` 理解 `NavDisplay` + `NavEntry` 的导航流程和多返回栈的实现
3. **数据流**：阅读 `MainScreen.kt` + `MainViewModel.kt` 理解 `Channel` 结果回传模式
4. **嵌套导航**：阅读 `MallScreen.kt` 理解页面内多步骤导航的实现
5. **动画**：阅读 `UserGalleryScreen.kt` 理解 `AnimatedContent` 深度定制的 SharedElement 模拟

---

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！在提交 PR 之前，请确保：

- 代码符合 Kotlin 编码规范
- 注释清晰完整
- 相关功能有适当的文档说明

---

## 📄 License

本项目采用 [MIT License](/LICENSE) 开源协议。

---

**Star ⭐** 这个项目，帮助更多开发者发现它！

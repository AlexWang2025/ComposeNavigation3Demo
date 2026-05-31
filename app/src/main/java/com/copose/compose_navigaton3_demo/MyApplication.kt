package com.copose.compose_navigaton3_demo

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Hilt 应用入口
 *
 * @HiltAndroidApp 触发 Hilt 的代码生成，
 * 为整个应用提供依赖注入容器。
 * 所有 @AndroidEntryPoint 标注的组件都可从此容器获取依赖。
 */
@HiltAndroidApp
class MyApplication : Application()

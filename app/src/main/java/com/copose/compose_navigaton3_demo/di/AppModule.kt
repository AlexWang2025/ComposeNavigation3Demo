package com.copose.compose_navigaton3_demo.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Hilt 依赖注入模块
 *
 * 在此声明无法直接标注 @Inject 的第三方依赖。
 * @InstallIn(SingletonComponent::class) 表示生命周期与 Application 绑定。
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule

package com.copose.compose_navigaton3_demo.model

import kotlinx.serialization.Serializable

@Serializable
data class UserBean(
    val id: Int,
    val name: String,
    val age: Int
)

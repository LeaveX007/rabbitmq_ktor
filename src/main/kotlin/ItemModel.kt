package com.michaelpfefferconsulting

import kotlinx.serialization.Serializable

@Serializable
data class ItemModel(
    val id: Int,
    val name: String,
)
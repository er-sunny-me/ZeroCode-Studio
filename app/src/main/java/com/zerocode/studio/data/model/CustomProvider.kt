package com.zerocode.studio.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CustomProvider(
    val id: String,
    val displayName: String,
    val baseUrl: String,
    val apiKey: String,
    val models: List<CustomModel>,
    val headers: List<CustomHeader>
)

@JsonClass(generateAdapter = true)
data class CustomModel(
    val id: String,
    val name: String,
    val isReasoning: Boolean
)

@JsonClass(generateAdapter = true)
data class CustomHeader(
    val name: String,
    val value: String
)

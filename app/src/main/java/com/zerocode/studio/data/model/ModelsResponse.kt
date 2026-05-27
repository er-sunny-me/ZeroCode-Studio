package com.zerocode.studio.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ModelsResponse(
    @Json(name = "data") val data: List<ModelItem>?
)

@JsonClass(generateAdapter = true)
data class ModelItem(
    @Json(name = "id") val id: String
)

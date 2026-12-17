package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class UploadRequest(
    val fileName: String,
    val mimeType: String,
    val size: Long,
    val purpose: String = "post",
)

@Serializable
data class UploadContractDto(
    val id: String,
    val cdnUrl: String,
    val uploadUrl: String? = null,
)

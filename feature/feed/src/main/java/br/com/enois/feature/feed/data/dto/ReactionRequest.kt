package br.com.enois.feature.feed.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReactionRequest(val type: String)

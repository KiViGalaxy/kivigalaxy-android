package com.kivi.kivigalaxyapp.data.model

data class SearchResult(
    val id: String = "",
    val name: String = "",
    val ownerName: String = "",
    val avatarUrl: String? = null,
    val vibe: String = "Futuristic",
    val energyPoints: Int = 0
)

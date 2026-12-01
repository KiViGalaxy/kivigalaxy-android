package com.kivi.kivigalaxyapp.data.model

data class GalaxyCluster(
    val id              : String       = "",
    val memberIds       : List<String> = emptyList(),
    val memberNames     : List<String> = emptyList(),
    val memberAvatarUrls: List<String?> = emptyList(),
    val createdAt       : Long         = 0L,
    val isActive        : Boolean      = true
)

package com.kivi.kivigalaxyapp.data.model

data class Galaxy(
    val id: String = "",
    val name: String = "My Galaxy",
    val ownerName: String = "Explorer",
    val energyPoints: Int = 0,
    val vibe: String = "Futuristic",
    val elements: List<GalaxyElement> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

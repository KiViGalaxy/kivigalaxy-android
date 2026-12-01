package com.kivi.kivigalaxyapp.data.model

import java.util.UUID

data class GalaxyElement(
    val id: String = UUID.randomUUID().toString(),
    val type: ElementType = ElementType.THOUGHT,
    val title: String = "",
    val content: String = "",
    val mediaUrl: String? = null,
    val positionX: Float = 0f,   // 0.0–1.0 normalized position
    val positionY: Float = 0f,   // 0.0–1.0 normalized position
    val createdAt: Long = System.currentTimeMillis(),
    val energyValue: Int = 10,
    val emoji: String? = null
)

package com.kivi.kivigalaxyapp.data.model

import java.util.UUID

data class SharedGalaxy(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val ownerIds: List<String> = emptyList(),
    val ownerNames: List<String> = emptyList(),
    val ownerAvatarUrls: List<String?> = emptyList(),
    val energyPoints: Int = 0,
    val elements: List<GalaxyElement> = emptyList(),
    val inviteStatus: InviteStatus = InviteStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)

enum class InviteStatus { PENDING, ACCEPTED, DECLINED }

package com.kivi.kivigalaxyapp.data.model

import java.util.UUID

data class PostReaction(
    val id        : String = UUID.randomUUID().toString(),
    val postId    : String = "",
    val userId    : String = "",
    val userName  : String = "",
    val emoji     : String = "⭐",   // ⭐ 🌌 🔥 💫 🪐 ⚡ 🌠
    val timestamp : Long   = System.currentTimeMillis()
)

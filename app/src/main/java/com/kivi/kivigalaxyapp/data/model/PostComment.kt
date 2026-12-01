package com.kivi.kivigalaxyapp.data.model

import java.util.UUID

data class PostComment(
    val id              : String       = UUID.randomUUID().toString(),
    val postId          : String       = "",
    val parentCommentId : String?      = null,    // null = top-level, else reply
    val authorId        : String       = "",
    val authorName      : String       = "",
    val authorAvatarUrl : String?      = null,
    val text            : String       = "",
    val reactionCount   : Int          = 0,
    val replyCount      : Int          = 0,
    val timestamp       : Long         = System.currentTimeMillis()
)

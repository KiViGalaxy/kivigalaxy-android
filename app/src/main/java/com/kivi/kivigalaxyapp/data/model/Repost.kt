package com.kivi.kivigalaxyapp.data.model

import java.util.UUID

data class Repost(
    val id             : String  = UUID.randomUUID().toString(),
    val originalPostId : String  = "",
    val reposterId     : String  = "",
    val reposterName   : String  = "",
    val quoteText      : String? = null,
    val timestamp      : Long    = System.currentTimeMillis()
)

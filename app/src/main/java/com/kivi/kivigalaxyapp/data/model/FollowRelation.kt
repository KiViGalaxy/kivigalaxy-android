package com.kivi.kivigalaxyapp.data.model

data class FollowRelation(
    val followerId  : String = "",
    val followingId : String = "",
    val timestamp   : Long   = 0L,
    val isMutual    : Boolean = false
)

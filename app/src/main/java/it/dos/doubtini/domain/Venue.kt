package it.dos.doubtini.domain

import java.util.UUID

data class Venue(
    val name: String,
    val id: String = UUID.randomUUID().toString(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

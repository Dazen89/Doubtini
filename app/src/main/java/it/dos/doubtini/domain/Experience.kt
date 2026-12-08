package it.dos.doubtini.domain

import java.util.UUID

data class Experience(
    val productId: String,
    val consumedAt: Long,
    /** Twice the star rating: 2..10 represents 1, 1.5, ... 5 stars. */
    val rating: Int,
    val id: String = UUID.randomUUID().toString(),
    val venueId: String? = null,
    val priceCents: Long? = null,
    val notes: String? = null,
    /** A managed private file name, never an external URI or absolute path. */
    val photoPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

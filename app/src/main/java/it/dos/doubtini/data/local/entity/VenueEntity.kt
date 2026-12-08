package it.dos.doubtini.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import it.dos.doubtini.domain.Venue

@Entity(tableName = "venues")
internal data class VenueEntity(
    @PrimaryKey val id: String,
    val name: String,
    val latitude: Double?,
    val longitude: Double?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

internal fun Venue.toEntity() = VenueEntity(
    id = id,
    name = name,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun VenueEntity.toDomain() = Venue(
    id = id,
    name = name,
    latitude = latitude,
    longitude = longitude,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

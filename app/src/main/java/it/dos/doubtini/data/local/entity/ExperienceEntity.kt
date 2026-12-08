package it.dos.doubtini.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import it.dos.doubtini.domain.Experience

@Entity(
    tableName = "experiences",
    foreignKeys = [
        ForeignKey(entity = ProductEntity::class, parentColumns = ["id"],
            childColumns = ["product_id"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = VenueEntity::class, parentColumns = ["id"],
            childColumns = ["venue_id"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [
        Index("product_id"), Index("venue_id"), Index("consumed_at"),
        Index(value = ["product_id", "venue_id", "consumed_at"]),
    ],
)
internal data class ExperienceEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "product_id") val productId: String,
    @ColumnInfo(name = "venue_id") val venueId: String?,
    @ColumnInfo(name = "consumed_at") val consumedAt: Long,
    val rating: Int,
    @ColumnInfo(name = "price_cents") val priceCents: Long?,
    @ColumnInfo(name = "photo_path") val photoPath: String?,
    val notes: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

internal fun Experience.toEntity() = ExperienceEntity(
    id = id,
    productId = productId,
    venueId = venueId,
    consumedAt = consumedAt,
    rating = rating,
    priceCents = priceCents,
    photoPath = photoPath,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun ExperienceEntity.toDomain() = Experience(
    id = id,
    productId = productId,
    venueId = venueId,
    consumedAt = consumedAt,
    rating = rating,
    priceCents = priceCents,
    photoPath = photoPath,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

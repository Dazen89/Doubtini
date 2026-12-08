package it.dos.doubtini.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import it.dos.doubtini.domain.Product
import it.dos.doubtini.domain.ProductCategory

@Entity(tableName = "products")
internal data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val producer: String?,
    val ingredients: String?,
    val vintage: String?,
    @ColumnInfo(name = "product_subtype") val productSubtype: String?,
    val style: String?,
    val aging: String?,
    val notes: String?,
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
)

internal fun Product.toEntity() = ProductEntity(
    id = id,
    name = name,
    category = category.name,
    producer = producer,
    ingredients = ingredients,
    vintage = vintage,
    productSubtype = productSubtype,
    style = style,
    aging = aging,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun ProductEntity.toDomain() = Product(
    id = id,
    name = name,
    category = ProductCategory.valueOf(category),
    producer = producer,
    ingredients = ingredients,
    vintage = vintage,
    productSubtype = productSubtype,
    style = style,
    aging = aging,
    notes = notes,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

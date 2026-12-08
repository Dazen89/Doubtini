package it.dos.doubtini.domain

import java.util.UUID

enum class ProductCategory { COCKTAIL, WINE, BEER, SPIRIT, NON_ALCOHOLIC, OTHER }

data class Product(
    val name: String,
    val category: ProductCategory,
    val id: String = UUID.randomUUID().toString(),
    val producer: String? = null,
    val ingredients: String? = null,
    val vintage: String? = null,
    val productSubtype: String? = null,
    val style: String? = null,
    val aging: String? = null,
    val notes: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
)

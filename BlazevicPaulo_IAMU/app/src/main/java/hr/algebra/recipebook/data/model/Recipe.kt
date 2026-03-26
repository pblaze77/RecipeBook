package hr.algebra.recipebook.data.model

import java.io.Serializable

data class Recipe(
    val id: Long? = null,
    val name: String,
    val ingredients: String,
    val instructions: String,
    val imageUrl: String? = null
) : Serializable
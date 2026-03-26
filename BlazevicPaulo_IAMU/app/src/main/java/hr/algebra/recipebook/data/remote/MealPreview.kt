package hr.algebra.recipebook.data.remote

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class MealPreview(
    @SerializedName("idMeal") val id: String,
    @SerializedName("strMeal") val name: String,
    @SerializedName("strMealThumb") val thumbnail: String
) : Serializable
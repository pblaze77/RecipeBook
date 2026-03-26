package hr.algebra.recipebook.data.remote

import com.google.gson.annotations.SerializedName

data class Category(
    @SerializedName("strCategory") val name: String,
    @SerializedName("strCategoryThumb") val thumbnail: String
)
package hr.algebra.recipebook.data.remote

import com.google.gson.annotations.SerializedName

data class MealPreviewResponse(
    @SerializedName("meals") val meals: List<MealPreview>
)
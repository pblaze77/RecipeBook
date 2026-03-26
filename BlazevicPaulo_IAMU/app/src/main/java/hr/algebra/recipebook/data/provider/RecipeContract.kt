package hr.algebra.recipebook.data.provider

import android.net.Uri
import android.provider.BaseColumns

object RecipeContract {

    const val AUTHORITY = "hr.algebra.recipebook.provider"

    val BASE_CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY")

    private const val PATH_RECIPES = "recipes"

    object Recipes : BaseColumns {
        val CONTENT_URI: Uri = BASE_CONTENT_URI.buildUpon().appendPath(PATH_RECIPES).build()

        const val TABLE_NAME = "recipes"

        const val COLUMN_NAME = "name"
        const val COLUMN_INGREDIENTS = "ingredients"
        const val COLUMN_INSTRUCTIONS = "instructions"
        const val COLUMN_IMAGE_URL = "image_url"
    }
}
package hr.algebra.recipebook.data.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.net.Uri
import hr.algebra.recipebook.data.local.DatabaseHelper

class RecipeProvider : ContentProvider() {

    private lateinit var dbHelper: DatabaseHelper

    companion object {
        private const val RECIPES = 100
        private const val RECIPE_ID = 101

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(RecipeContract.AUTHORITY, "recipes", RECIPES)
            addURI(RecipeContract.AUTHORITY, "recipes/#", RECIPE_ID)
        }
    }

    override fun onCreate(): Boolean {
        dbHelper = DatabaseHelper(context!!)
        return true
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor?

        when (uriMatcher.match(uri)) {
            RECIPES -> {
                cursor = db.query(
                    RecipeContract.Recipes.TABLE_NAME,
                    projection,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    sortOrder
                )
            }
            else -> throw IllegalArgumentException("Unknown URI: $uri")
        }
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        val db = dbHelper.writableDatabase
        val id: Long

        when (uriMatcher.match(uri)) {
            RECIPES -> {
                id = db.insert(RecipeContract.Recipes.TABLE_NAME, null, values)
            }
            else -> throw IllegalArgumentException("Insertion is not supported for $uri")
        }
        return Uri.withAppendedPath(uri, id.toString())
    }

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        val db = dbHelper.writableDatabase
        val rowsUpdated: Int

        when (uriMatcher.match(uri)) {
            RECIPES -> {
                rowsUpdated = db.update(RecipeContract.Recipes.TABLE_NAME, values, selection, selectionArgs)
            }
            else -> throw IllegalArgumentException("Update is not supported for $uri")
        }
        return rowsUpdated
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int {
        val db = dbHelper.writableDatabase
        val rowsDeleted: Int

        when (uriMatcher.match(uri)) {
            RECIPES -> {
                rowsDeleted = db.delete(RecipeContract.Recipes.TABLE_NAME, selection, selectionArgs)
            }
            else -> throw IllegalArgumentException("Deletion is not supported for $uri")
        }
        return rowsDeleted
    }

    override fun getType(uri: Uri): String? {
        return null
    }
}
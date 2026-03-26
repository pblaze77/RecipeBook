package hr.algebra.recipebook.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import hr.algebra.recipebook.data.model.Recipe

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_VERSION = 2
        private const val DATABASE_NAME = "RecipeBook.db"
        const val TABLE_RECIPES = "recipes"
        const val COLUMN_ID = "_id"
        const val COLUMN_NAME = "name"
        const val COLUMN_INGREDIENTS = "ingredients"
        const val COLUMN_INSTRUCTIONS = "instructions"
        const val COLUMN_IMAGE_URL = "image_url"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = ("CREATE TABLE " + TABLE_RECIPES + "("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_NAME + " TEXT,"
                + COLUMN_INGREDIENTS + " TEXT,"
                + COLUMN_INSTRUCTIONS + " TEXT,"
                + COLUMN_IMAGE_URL + " TEXT" + ")")
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_RECIPES")
        onCreate(db)
    }

    fun addRecipe(recipe: Recipe) {
        val values = ContentValues()
        values.put(COLUMN_NAME, recipe.name)
        values.put(COLUMN_INGREDIENTS, recipe.ingredients)
        values.put(COLUMN_INSTRUCTIONS, recipe.instructions)
        values.put(COLUMN_IMAGE_URL, recipe.imageUrl)

        val db = this.writableDatabase
        db.insert(TABLE_RECIPES, null, values)
        db.close()
    }

    fun getAllRecipes(): List<Recipe> {
        val recipeList = mutableListOf<Recipe>()
        val selectQuery = "SELECT * FROM $TABLE_RECIPES"

        val db = this.readableDatabase
        val cursor: Cursor? = db.rawQuery(selectQuery, null)

        cursor?.use {
            if (it.moveToFirst()) {
                do {
                    val idIndex = it.getColumnIndex(COLUMN_ID)
                    val nameIndex = it.getColumnIndex(COLUMN_NAME)
                    val ingredientsIndex = it.getColumnIndex(COLUMN_INGREDIENTS)
                    val instructionsIndex = it.getColumnIndex(COLUMN_INSTRUCTIONS)
                    val imageUrlIndex = it.getColumnIndex(COLUMN_IMAGE_URL)

                    if (nameIndex != -1 && ingredientsIndex != -1 && instructionsIndex != -1 && imageUrlIndex != -1) {
                        val recipe = Recipe(
                            id = it.getLong(idIndex),
                            name = it.getString(nameIndex),
                            ingredients = it.getString(ingredientsIndex),
                            instructions = it.getString(instructionsIndex),
                            imageUrl = it.getString(imageUrlIndex)
                        )
                        recipeList.add(recipe)
                    }
                } while (it.moveToNext())
            }
        }
        db.close()
        return recipeList
    }

    fun deleteRecipe(recipeId: Long) {
        val db = this.writableDatabase
        db.delete(TABLE_RECIPES, "$COLUMN_ID = ?", arrayOf(recipeId.toString()))
        db.close()
    }
}
package hr.algebra.recipebook.ui

import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.provider.BaseColumns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import hr.algebra.recipebook.R
import hr.algebra.recipebook.data.provider.RecipeContract

class EditRecipeActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_recipe)

        val toolbar: Toolbar = findViewById(R.id.toolbar_edit)
        setSupportActionBar(toolbar)
        supportActionBar?.title = "Edit Recipe"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val nameEditText: EditText = findViewById(R.id.editTextName)
        val ingredientsEditText: EditText = findViewById(R.id.editTextIngredients)
        val instructionsEditText: EditText = findViewById(R.id.editTextInstructions)
        val saveButton: Button = findViewById(R.id.buttonSave)

        val name = intent.getStringExtra(EXTRA_NAME)
        val ingredients = intent.getStringExtra(EXTRA_INGREDIENTS)
        val instructions = intent.getStringExtra(EXTRA_INSTRUCTIONS)
        val recipeId = intent.getLongExtra("EXTRA_ID", -1)
        if (recipeId == -1L) {
            Toast.makeText(this, "Error: Invalid recipe ID", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        nameEditText.setText(name)
        ingredientsEditText.setText(ingredients)
        instructionsEditText.setText(instructions)

        saveButton.setOnClickListener {
            val updatedName = nameEditText.text.toString()
            val updatedIngredients = ingredientsEditText.text.toString()
            val updatedInstructions = instructionsEditText.text.toString()

            val values = ContentValues().apply {
                put(RecipeContract.Recipes.COLUMN_NAME, updatedName)
                put(RecipeContract.Recipes.COLUMN_INGREDIENTS, updatedIngredients)
                put(RecipeContract.Recipes.COLUMN_INSTRUCTIONS, updatedInstructions)
            }

            val selection = "${BaseColumns._ID} = ?"
            val selectionArgs = arrayOf(recipeId.toString())

            contentResolver.update(
                RecipeContract.Recipes.CONTENT_URI,
                values,
                selection,
                selectionArgs
            )

            val resultIntent = Intent().apply {
                putExtra(EXTRA_NAME, updatedName)
                putExtra(EXTRA_INGREDIENTS, updatedIngredients)
                putExtra(EXTRA_INSTRUCTIONS, updatedInstructions)
            }
            setResult(RESULT_OK, resultIntent)

            Toast.makeText(this, "Recipe updated!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
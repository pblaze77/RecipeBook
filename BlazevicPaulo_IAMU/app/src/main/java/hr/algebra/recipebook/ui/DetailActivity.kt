package hr.algebra.recipebook.ui

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import androidx.core.view.MenuProvider
import androidx.viewpager2.widget.ViewPager2
import coil.load
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import hr.algebra.recipebook.R
import android.util.Log
import android.widget.ProgressBar
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import hr.algebra.recipebook.data.remote.Meal
import hr.algebra.recipebook.data.remote.RetrofitClient
import kotlinx.coroutines.launch

const val EXTRA_ID = "EXTRA_ID"
const val EXTRA_NAME = "EXTRA_NAME"
const val EXTRA_IMAGE_URL = "EXTRA_IMAGE_URL"
const val EXTRA_INGREDIENTS = "EXTRA_INGREDIENTS"
const val EXTRA_INSTRUCTIONS = "EXTRA_INSTRUCTIONS"
const val EXTRA_SHOW_SAVE_BUTTON = "EXTRA_SHOW_SAVE_BUTTON"


class DetailActivity : AppCompatActivity() {

    private var fullMeal: Meal? = null
    private lateinit var progressBar: ProgressBar

    private val editRecipeLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val toolbar: Toolbar = findViewById(R.id.toolbar_detail)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        progressBar = findViewById(R.id.progressBar_detail) // Make sure this ID exists in your activity_detail.xml

        // Check if we are viewing a local or online recipe
        if (intent.hasExtra(EXTRA_MEAL_ID)) {
            // It's an online recipe, we need to fetch it
            val mealId = intent.getStringExtra(EXTRA_MEAL_ID)
            if (mealId != null) {
                fetchMealDetails(mealId)
            }
        } else {
            // It's a local recipe, the data is already in the intent
            populateUiFromIntent()
        }
    }

    private fun fetchMealDetails(mealId: String) {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.lookupMealById(mealId)
                fullMeal = response.meals?.firstOrNull()
                if (fullMeal != null) {
                    populateUiWithMeal(fullMeal!!)
                } else {
                    Toast.makeText(this@DetailActivity, "Error: Could not load details.", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Log.e("DetailActivity", "Error fetching details", e)
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    private fun populateUiFromIntent() {
        val name = intent.getStringExtra(EXTRA_NAME)
        val imageUrl = intent.getStringExtra(EXTRA_IMAGE_URL)
        val ingredients = intent.getStringExtra(EXTRA_INGREDIENTS)
        val instructions = intent.getStringExtra(EXTRA_INSTRUCTIONS)
        val recipeId = intent.getLongExtra(EXTRA_ID, -1)

        supportActionBar?.title = name
        val mealImageView: ImageView = findViewById(R.id.imageViewMeal)
        mealImageView.load(imageUrl) { placeholder(R.drawable.ic_local_recipe) }

        setupViewPagerAndTabs(ingredients, instructions)
        setupFab(false, null) // Hide FAB for local recipes
        setupMenu(true, recipeId) // Show Edit menu for local recipes
    }

    private fun populateUiWithMeal(meal: Meal) {
        supportActionBar?.title = meal.name
        val mealImageView: ImageView = findViewById(R.id.imageViewMeal)
        mealImageView.load(meal.strMealThumb) { placeholder(R.drawable.ic_local_recipe) }

        setupViewPagerAndTabs(meal.getFormattedIngredients(), meal.instructions)
        setupFab(true, meal) // Show FAB for online recipes
        setupMenu(false, -1) // Hide Edit menu for online recipes
    }

    private fun setupViewPagerAndTabs(ingredients: String?, instructions: String?) {
        val viewPager: ViewPager2 = findViewById(R.id.viewPager)
        val tabLayout: TabLayout = findViewById(R.id.tabLayout)
        val pagerAdapter = DetailPagerAdapter(
            this,
            ingredients ?: "No ingredients provided.",
            instructions ?: "No instructions provided."
        )
        viewPager.adapter = pagerAdapter
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Ingredients"
                1 -> "Instructions"
                else -> null
            }
        }.attach()
    }

    private fun setupFab(isVisible: Boolean, meal: Meal?) {
        val fab: FloatingActionButton = findViewById(R.id.fab_save_favorite)
        if (isVisible && meal != null) {
            fab.visibility = View.VISIBLE
            fab.setOnClickListener { view ->
                val values = android.content.ContentValues().apply {
                    put(hr.algebra.recipebook.data.provider.RecipeContract.Recipes.COLUMN_NAME, meal.name)
                    put(hr.algebra.recipebook.data.provider.RecipeContract.Recipes.COLUMN_INGREDIENTS, meal.getFormattedIngredients())
                    put(hr.algebra.recipebook.data.provider.RecipeContract.Recipes.COLUMN_INSTRUCTIONS, meal.instructions)
                    put(hr.algebra.recipebook.data.provider.RecipeContract.Recipes.COLUMN_IMAGE_URL, meal.strMealThumb)
                }
                contentResolver.insert(hr.algebra.recipebook.data.provider.RecipeContract.Recipes.CONTENT_URI, values)
                Snackbar.make(view, "${meal.name} saved to favorites!", Snackbar.LENGTH_LONG).show()
            }
        } else {
            fab.visibility = View.GONE
        }
    }

    private fun setupMenu(isVisible: Boolean, recipeId: Long) {
        addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                if (isVisible) {
                    menuInflater.inflate(R.menu.detail_menu, menu)
                }
            }
            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_edit -> {
                        val intent = Intent(this@DetailActivity, EditRecipeActivity::class.java).apply {
                            putExtra(EXTRA_ID, recipeId)
                            putExtra(EXTRA_NAME, supportActionBar?.title)
                            // We need to get the data from the fragments for editing
                            // This part is complex with ViewPager, for now we pass what we have
                            putExtra(EXTRA_INGREDIENTS, fullMeal?.getFormattedIngredients() ?: intent.getStringExtra(EXTRA_INGREDIENTS))
                            putExtra(EXTRA_INSTRUCTIONS, fullMeal?.instructions ?: intent.getStringExtra(EXTRA_INSTRUCTIONS))
                        }
                        editRecipeLauncher.launch(intent)
                        true
                    }
                    else -> false
                }
            }
        })
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
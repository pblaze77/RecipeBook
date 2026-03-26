package hr.algebra.recipebook.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.BaseColumns
import android.view.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import hr.algebra.recipebook.R
import hr.algebra.recipebook.data.provider.RecipeContract
import hr.algebra.recipebook.data.model.Recipe
import hr.algebra.recipebook.util.sortOrder

class LocalRecipesFragment : Fragment() {

    interface OnBrowseOnlineClickListener {
        fun onBrowseOnlineClicked()
    }

    private var listener: OnBrowseOnlineClickListener? = null

    private lateinit var recipeAdapter: RecipeAdapter
    private val recipeList = mutableListOf<Recipe>()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnBrowseOnlineClickListener) {
            listener = context
        } else {
            throw RuntimeException("$context must implement OnBrowseOnlineClickListener")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_local_recipes, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val actionBar = (activity as? AppCompatActivity)?.supportActionBar
        actionBar?.title = "My Recipes"
        actionBar?.setDisplayHomeAsUpEnabled(false)

        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerViewRecipes)
        val fab: FloatingActionButton = view.findViewById(R.id.fab_browse_online)

        setupRecyclerView(recyclerView)

        fab.setOnClickListener {
            listener?.onBrowseOnlineClicked()
        }

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_menu, menu)
            }

            override fun onPrepareMenu(menu: Menu) {
                val prefs = requireActivity().getSharedPreferences("RecipeBookPrefs", Context.MODE_PRIVATE)

                if (prefs.sortOrder == "A_Z") {
                    menu.findItem(R.id.action_sort_az)?.isChecked = true
                } else {
                    menu.findItem(R.id.action_sort_za)?.isChecked = true
                }
                super.onPrepareMenu(menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                menuItem.isChecked = true
                val prefs = requireActivity().getSharedPreferences("RecipeBookPrefs", Context.MODE_PRIVATE)
                when (menuItem.itemId) {
                    R.id.action_sort_az -> prefs.sortOrder = "A_Z"
                    R.id.action_sort_za -> prefs.sortOrder = "Z_A"
                    else -> return false
                }
                refreshRecipeList()
                return true
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    override fun onResume() {
        super.onResume()
        refreshRecipeList()
    }

    private fun setupRecyclerView(recyclerView: RecyclerView) {
        recipeAdapter = RecipeAdapter(
            recipeList,
            onItemClick = { selectedRecipe ->
                val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                    putExtra("EXTRA_ID", selectedRecipe.id)
                    putExtra(EXTRA_NAME, selectedRecipe.name)
                    putExtra(EXTRA_IMAGE_URL, selectedRecipe.imageUrl)
                    putExtra(EXTRA_INGREDIENTS, selectedRecipe.ingredients)
                    putExtra(EXTRA_INSTRUCTIONS, selectedRecipe.instructions)
                    putExtra(EXTRA_SHOW_SAVE_BUTTON, false)
                }
                startActivity(intent)
            },
            onDeleteClick = { recipeToDelete ->
                handleDeleteRecipe(recipeToDelete)
            }
        )
        recyclerView.adapter = recipeAdapter
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun handleDeleteRecipe(recipe: Recipe) {
        recipe.id?.let { id ->
            val selection = "${BaseColumns._ID} = ?"
            val selectionArgs = arrayOf(id.toString())

            requireContext().contentResolver.delete(
                RecipeContract.Recipes.CONTENT_URI,
                selection,
                selectionArgs
            )
            refreshRecipeList()
        }
    }

    private fun refreshRecipeList() {
        val prefs = requireActivity().getSharedPreferences("RecipeBookPrefs", Context.MODE_PRIVATE)
        val sortOrder = prefs.sortOrder

        val cursor = requireContext().contentResolver.query(
            RecipeContract.Recipes.CONTENT_URI,
            null,
            null,
            null,
            null
        )

        val recipesFromDb = mutableListOf<Recipe>()
        cursor?.use {
            while (it.moveToNext()) {
                val recipe = Recipe(
                    id = it.getLong(it.getColumnIndexOrThrow(BaseColumns._ID)),
                    name = it.getString(it.getColumnIndexOrThrow(RecipeContract.Recipes.COLUMN_NAME)),
                    ingredients = it.getString(it.getColumnIndexOrThrow(RecipeContract.Recipes.COLUMN_INGREDIENTS)),
                    instructions = it.getString(it.getColumnIndexOrThrow(RecipeContract.Recipes.COLUMN_INSTRUCTIONS)),
                    imageUrl = it.getString(it.getColumnIndexOrThrow(RecipeContract.Recipes.COLUMN_IMAGE_URL))
                )
                recipesFromDb.add(recipe)
            }
        }
        recipeList.clear()
        recipeList.addAll(recipesFromDb)

        when (sortOrder) {
            "A_Z" -> recipeList.sortBy { it.name }
            "Z_A" -> recipeList.sortByDescending { it.name }
        }
        recipeAdapter.notifyDataSetChanged()
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}
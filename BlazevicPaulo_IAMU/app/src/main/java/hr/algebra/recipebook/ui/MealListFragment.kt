package hr.algebra.recipebook.ui

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import hr.algebra.recipebook.R
import hr.algebra.recipebook.data.remote.RetrofitClient
import kotlinx.coroutines.launch

const val EXTRA_MEAL_ID = "EXTRA_MEAL_ID"

class MealListFragment : Fragment() {

    private lateinit var mealPreviewAdapter: MealPreviewAdapter

    companion object {
        private const val ARG_CATEGORY_NAME = "category_name"
        fun newInstance(categoryName: String) =
            MealListFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CATEGORY_NAME, categoryName)
                }
            }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_meal_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val categoryName = requireArguments().getString(ARG_CATEGORY_NAME) ?: "Recipes"

        (activity as? AppCompatActivity)?.supportActionBar?.title = categoryName
        (activity as? AppCompatActivity)?.supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView_browse)
        val progressBar: ProgressBar = view.findViewById(R.id.progressBar_browse)

        setupRecyclerView(recyclerView)
        fetchMeals(categoryName, progressBar)
    }

    private fun setupRecyclerView(recyclerView: RecyclerView) {
        mealPreviewAdapter = MealPreviewAdapter(emptyList()) { mealPreview ->
            val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra(EXTRA_MEAL_ID, mealPreview.id)
            }
            startActivity(intent)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = mealPreviewAdapter
    }

    private fun fetchMeals(categoryName: String, progressBar: ProgressBar) {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.filterByCategory(categoryName)
                mealPreviewAdapter.updateData(response.meals)
            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error fetching meals: ${e.message}", Snackbar.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
}
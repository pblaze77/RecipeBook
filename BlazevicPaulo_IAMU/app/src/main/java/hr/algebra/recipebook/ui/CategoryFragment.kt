package hr.algebra.recipebook.ui

import android.content.Context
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
import hr.algebra.recipebook.data.remote.Category
import hr.algebra.recipebook.data.remote.RetrofitClient
import kotlinx.coroutines.launch

class CategoryFragment : Fragment() {

    interface OnCategoryClickListener {
        fun onCategoryClicked(category: Category)
    }
    private var listener: OnCategoryClickListener? = null

    private lateinit var categoryAdapter: CategoryAdapter

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is OnCategoryClickListener) {
            listener = context
        } else {
            throw RuntimeException("$context must implement OnCategoryClickListener")
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_category, container, false) // Use a simple layout with a RecyclerView and ProgressBar
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as? AppCompatActivity)?.supportActionBar?.title = "Browse Categories"
        (activity as? AppCompatActivity)?.supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val recyclerView: RecyclerView = view.findViewById(R.id.recyclerView_category) // Make sure ID matches your layout
        val progressBar: ProgressBar = view.findViewById(R.id.progressBar_category) // Make sure ID matches your layout

        categoryAdapter = CategoryAdapter(emptyList()) { category ->
            listener?.onCategoryClicked(category)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = categoryAdapter

        fetchCategories(progressBar)
    }

    private fun fetchCategories(progressBar: ProgressBar) {
        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.apiService.getCategories()
                categoryAdapter = CategoryAdapter(response.categories) { category ->
                    listener?.onCategoryClicked(category)
                }
                view?.findViewById<RecyclerView>(R.id.recyclerView_category)?.adapter = categoryAdapter
            } catch (e: Exception) {
                Snackbar.make(requireView(), "Error fetching categories: ${e.message}", Snackbar.LENGTH_LONG).show()
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }
}
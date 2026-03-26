package hr.algebra.recipebook.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import hr.algebra.recipebook.R

private const val ARG_INGREDIENTS = "ingredients_text"

class IngredientsFragment : Fragment() {
    private var ingredientsText: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            ingredientsText = it.getString(ARG_INGREDIENTS)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ingredients, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val textView: TextView = view.findViewById(R.id.textViewIngredientsContent)
        textView.text = ingredientsText
    }

    companion object {
        @JvmStatic
        fun newInstance(ingredients: String) =
            IngredientsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_INGREDIENTS, ingredients)
                }
            }
    }
}
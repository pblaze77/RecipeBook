package hr.algebra.recipebook.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import hr.algebra.recipebook.R
import hr.algebra.recipebook.data.remote.Category

class CategoryAdapter(
    private var categories: List<Category>,
    private val onCategoryClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val nameTextView: TextView = itemView.findViewById(R.id.textViewRecipeName)
        private val thumbImageView: ImageView = itemView.findViewById(R.id.imageViewRecipeThumb)
        private val deleteIcon: ImageView = itemView.findViewById(R.id.imageViewDelete)

        fun bind(category: Category) {
            nameTextView.text = category.name
            thumbImageView.load(category.thumbnail) { placeholder(R.drawable.ic_local_recipe) }
            deleteIcon.visibility = View.GONE
            itemView.setOnClickListener { onCategoryClick(category) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_recipe, parent, false)
        return CategoryViewHolder(view)
    }

    override fun getItemCount(): Int = categories.size

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(categories[position])
    }
}
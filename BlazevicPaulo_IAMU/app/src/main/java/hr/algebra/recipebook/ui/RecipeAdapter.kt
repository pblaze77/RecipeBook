package hr.algebra.recipebook.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import hr.algebra.recipebook.R
import hr.algebra.recipebook.data.model.Recipe

class RecipeAdapter(
    private val recipes: List<Recipe>,
    private val onItemClick: (Recipe) -> Unit,
    private val onDeleteClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    inner class RecipeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val recipeNameTextView: TextView = itemView.findViewById(R.id.textViewRecipeName)
        val deleteIcon: ImageView = itemView.findViewById(R.id.imageViewDelete)
        val thumbImageView: ImageView = itemView.findViewById(R.id.imageViewRecipeThumb)

        init {
            itemView.setOnClickListener {
                onItemClick(recipes[adapterPosition])
            }

            deleteIcon.setOnClickListener {
                onDeleteClick(recipes[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.list_item_recipe, parent, false)
        return RecipeViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = recipes[position]
        holder.recipeNameTextView.text = recipe.name
        if (!recipe.imageUrl.isNullOrBlank()) {
            holder.thumbImageView.load(recipe.imageUrl) {
                placeholder(R.drawable.ic_local_recipe)
                error(R.drawable.ic_local_recipe)
            }
        } else {
            holder.thumbImageView.setImageResource(R.drawable.ic_local_recipe)
        }
    }

    override fun getItemCount(): Int {
        return recipes.size
    }
}
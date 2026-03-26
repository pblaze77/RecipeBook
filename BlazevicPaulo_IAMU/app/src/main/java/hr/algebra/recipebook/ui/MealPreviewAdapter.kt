package hr.algebra.recipebook.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import hr.algebra.recipebook.R
import hr.algebra.recipebook.data.remote.Meal
import hr.algebra.recipebook.data.remote.MealPreview

class MealPreviewAdapter(
    private var meals: List<MealPreview>,
    private val onItemClick: (MealPreview) -> Unit
) : RecyclerView.Adapter<MealPreviewAdapter.MealViewHolder>() {


    inner class MealViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val recipeNameTextView: TextView = itemView.findViewById(R.id.textViewRecipeName)
        val deleteIcon: ImageView = itemView.findViewById(R.id.imageViewDelete)
        val thumbImageView: ImageView = itemView.findViewById(R.id.imageViewRecipeThumb)

        init {
            itemView.setOnClickListener {
                onItemClick(meals[adapterPosition])
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_recipe, parent, false)
        return MealViewHolder(view)
    }

    override fun onBindViewHolder(holder: MealViewHolder, position: Int) {
        val meal = meals[position]
        holder.recipeNameTextView.text = meal.name
        holder.deleteIcon.visibility = View.GONE

        holder.thumbImageView.load(meal.thumbnail) {
            placeholder(R.drawable.ic_local_recipe)
        }
    }

    override fun getItemCount(): Int {
        return meals.size
    }

    fun updateData(newMeals: List<MealPreview>) {
        meals = newMeals
        notifyDataSetChanged()
    }
}
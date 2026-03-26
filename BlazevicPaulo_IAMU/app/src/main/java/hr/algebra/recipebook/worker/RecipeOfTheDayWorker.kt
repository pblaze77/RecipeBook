package hr.algebra.recipebook.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import hr.algebra.recipebook.data.remote.RetrofitClient
import hr.algebra.recipebook.util.NotificationHelper

class RecipeOfTheDayWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("RecipeWorker", "Worker started")
        try {
            val response = RetrofitClient.apiService.getRandomMeal()
            val meal = response.meals?.firstOrNull()

            if (meal != null) {
                Log.d("RecipeWorker", "Fetched meal: ${meal.name}")
                NotificationHelper.showNotification(context, meal)
            } else {
                Log.d("RecipeWorker", "No meal fetched.")
                return Result.failure()
            }

            return Result.success()

        } catch (e: Exception) {
            Log.e("RecipeWorker", "Worker failed", e)
            return Result.retry()
        }
    }
}
package hr.algebra.recipebook

import android.app.Application
import androidx.work.*
import hr.algebra.recipebook.util.NotificationHelper
import hr.algebra.recipebook.worker.RecipeOfTheDayWorker
import java.util.concurrent.TimeUnit

class RecipeBookApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        NotificationHelper.createNotificationChannel(this)

        scheduleRecipeOfTheDayWorker()
    }

    private fun scheduleRecipeOfTheDayWorker() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val periodicWorkRequest = PeriodicWorkRequestBuilder<RecipeOfTheDayWorker>(
            15,
            TimeUnit.MINUTES
        ).setConstraints(constraints).build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "RecipeOfTheDayWork",
            ExistingPeriodicWorkPolicy.KEEP,
            periodicWorkRequest
        )
    }
}
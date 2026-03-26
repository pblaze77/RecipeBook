package hr.algebra.recipebook.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import hr.algebra.recipebook.R
import hr.algebra.recipebook.data.remote.Meal
import hr.algebra.recipebook.ui.*

object NotificationHelper {

    private const val CHANNEL_ID = "recipe_of_the_day_channel"
    private const val NOTIFICATION_ID = 1

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Recipe of the Day"
            val descriptionText = "Notifications for the daily recipe suggestion"
            val importance = NotificationManager.IMPORTANCE_DEFAULT
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showNotification(context: Context, meal: Meal) {
        val intent = Intent(context, DetailActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(EXTRA_NAME, meal.name)
            putExtra(EXTRA_IMAGE_URL, meal.strMealThumb)
            putExtra(EXTRA_INGREDIENTS, meal.getFormattedIngredients())
            putExtra(EXTRA_INSTRUCTIONS, meal.instructions)
            putExtra(EXTRA_SHOW_SAVE_BUTTON, true)
        }

        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_local_recipe)
            .setContentTitle("Try this for lunch today!")
            .setContentText(meal.name)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("A delicious recipe for ${meal.name} is waiting for you."))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, builder.build())
    }
}
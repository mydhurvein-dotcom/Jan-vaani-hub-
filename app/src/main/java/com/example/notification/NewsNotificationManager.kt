package com.example.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

class NewsNotificationManager(private val context: Context) {

    companion object {
        const val CHANNEL_ID = "jan_vaani_news_channel"
        const val EXTRA_ARTICLE_ID = "extra_article_id"
        private var notificationIdCounter = 1001
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = context.getString(R.string.notification_channel_name)
            val descriptionText = context.getString(R.string.notification_channel_desc)
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
                enableVibration(true)
                enableLights(true)
            }
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun sendBreakingNewsNotification(
        articleId: String,
        title: String,
        summary: String,
        category: String = "ब्रेकिंग न्यूज़"
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_ARTICLE_ID, articleId)
        }

        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            articleId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("🚨 $category: $title")
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$summary\n\nजनवाणी हब पर विस्तृत रिपोर्ट पढ़ें।"))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationIdCounter++, builder.build())
    }

    fun triggerTestNotification() {
        sendBreakingNewsNotification(
            articleId = "jv_001",
            title = "जल जीवन मिशन: 85% ग्रामीण परिवारों तक पहुंचा शुद्ध पेयजल",
            summary = "क्षेत्रीय समीक्षा बैठक में जारी नए आंकड़ों के अनुसार जिले के 45 ग्राम पंचायतों में विशेष नल कनेक्शन अभियान पूर्ण।",
            category = "जनवाणी ब्रेकिंग अलर्ट"
        )
    }
}

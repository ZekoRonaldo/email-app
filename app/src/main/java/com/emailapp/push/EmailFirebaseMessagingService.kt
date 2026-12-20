package com.emailapp.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.emailapp.MainActivity
import com.emailapp.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EmailFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        const val CHANNEL_ID_DEFAULT = "email_default"
        const val CHANNEL_ID_VIP = "email_vip"
        const val CHANNEL_ID_BUNDLE = "email_bundle"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send token to backend for push registration
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val notification = message.notification
        val data = message.data

        if (notification != null) {
            showNotification(
                title = notification.title ?: "New email",
                body = notification.body ?: "",
                accountId = data["accountId"],
                threadId = data["threadId"],
                isVip = data["isVip"] == "true",
                bundleId = data["bundleId"]
            )
        }
    }

    private fun showNotification(
        title: String,
        body: String,
        accountId: String?,
        threadId: String?,
        isVip: Boolean,
        bundleId: String?
    ) {
        val channelId = when {
            isVip -> CHANNEL_ID_VIP
            bundleId != null -> CHANNEL_ID_BUNDLE
            else -> CHANNEL_ID_DEFAULT
        }

        createNotificationChannel(channelId)

        val intent = Intent(this, MainActivity::class.java).apply {
            threadId?.let { putExtra("threadId", it) }
            accountId?.let { putExtra("accountId", it) }
            bundleId?.let { putExtra("bundleId", it) }
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(if (isVip) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_EMAIL)

        // Add quick actions
        builder.addAction(
            NotificationCompat.Action.Builder(
                R.drawable.ic_archive,
                "Archive",
                getActionPendingIntent("ARCHIVE", threadId)
            ).build()
        )
        builder.addAction(
            NotificationCompat.Action.Builder(
                R.drawable.ic_reply,
                "Reply",
                getActionPendingIntent("REPLY", threadId)
            ).build()
        )

        NotificationManagerCompat.from(this).notify(
            threadId?.hashCode() ?: System.currentTimeMillis().toInt(),
            builder.build()
        )
    }

    private fun getActionPendingIntent(action: String, threadId: String?): PendingIntent {
        val intent = Intent(this, NotificationActionReceiver::class.java).apply {
            putExtra("action", action)
            threadId?.let { putExtra("threadId", it) }
        }
        return PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    private fun createNotificationChannel(channelId: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(channelId) == null) {
                val importance = when (channelId) {
                    CHANNEL_ID_VIP -> NotificationManager.IMPORTANCE_HIGH
                    else -> NotificationManager.IMPORTANCE_DEFAULT
                }
                val channel = NotificationChannel(channelId, getChannelName(channelId), importance).apply {
                    description = getChannelDescription(channelId)
                    enableVibration(channelId != CHANNEL_ID_DEFAULT)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun getChannelName(channelId: String): String = when (channelId) {
        CHANNEL_ID_DEFAULT -> "Email notifications"
        CHANNEL_ID_VIP -> "VIP emails"
        CHANNEL_ID_BUNDLE -> "Bundle notifications"
        else -> "Email"
    }

    private fun getChannelDescription(channelId: String): String = when (channelId) {
        CHANNEL_ID_DEFAULT -> "General email notifications"
        CHANNEL_ID_VIP -> "High priority emails from VIP senders"
        CHANNEL_ID_BUNDLE -> "Bundled email notifications"
        else -> "Email notifications"
    }
}
package com.emailapp.push

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkManager
import com.emailapp.sync.SyncWork
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.EntryPointAccessors

@AndroidEntryPoint
class NotificationActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.getStringExtra("action") ?: return
        val threadId = intent.getStringExtra("threadId")

        when (action) {
            "ARCHIVE" -> {
                if (threadId != null) {
                    // Trigger archive work
                    val work = OneTimeWorkRequest.Builder(SyncWork::class.java)
                        .setInputData(androidx.work.Data.Builder()
                            .putString("action", "ARCHIVE_THREAD")
                            .putString("threadId", threadId)
                            .build())
                        .build()
                    WorkManager.getInstance(context).enqueue(work)
                }
            }
            "REPLY" -> {
                if (threadId != null) {
                    // Open compose screen for reply
                    val replyIntent = Intent(context, com.emailapp.MainActivity::class.java).apply {
                        putExtra("action", "REPLY")
                        putExtra("threadId", threadId)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    context.startActivity(replyIntent)
                }
            }
            "SNOOZE" -> {
                // Handle snooze
            }
        }
    }
}
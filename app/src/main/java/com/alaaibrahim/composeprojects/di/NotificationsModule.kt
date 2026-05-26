package com.alaaibrahim.composeprojects.di

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.alaaibrahim.composeprojects.MainActivity
import com.alaaibrahim.composeprojects.R
import com.alaaibrahim.composeprojects.stop_watch.StopWatchService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ServiceComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ServiceScoped

@Module
@InstallIn(ServiceComponent::class)
class NotificationsModule {

    @ServiceScoped
    @Provides
    fun provideNotificationBuilder(
        @ApplicationContext context: Context
    ): NotificationCompat.Builder {
        return NotificationCompat.Builder(context, "stopwatch_channel")
            .setContentTitle("Stopwatch")
            .setContentText("00:00:00")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(
                PendingIntent.getActivity(
                    context, 103, Intent(
                        context,
                        MainActivity::class.java
                    ), PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(
                0, "Stale", PendingIntent.getService(
                    context, 101, Intent(
                        context,
                        StopWatchService::class.java
                    ).also {
                        it.action = StopWatchService.ACTION_STALE
                    }, PendingIntent.FLAG_IMMUTABLE
                )
            )
            .addAction(
                0, "Running", PendingIntent.getService(
                    context, 102, Intent(
                        context,
                        StopWatchService::class.java
                    ).also {
                        it.action = StopWatchService.ACTION_RUNNING
                    }, PendingIntent.FLAG_IMMUTABLE
                )
            )
            .setPriority(NotificationCompat.PRIORITY_LOW)
    }

    @ServiceScoped
    @Provides
    fun provideNotificationManager(
        @ApplicationContext context: Context
    ): NotificationManager {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "stopwatch_channel",
                "Stopwatch Notifications",
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }
        return notificationManager
    }

}
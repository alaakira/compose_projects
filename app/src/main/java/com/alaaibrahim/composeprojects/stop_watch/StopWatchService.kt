package com.alaaibrahim.composeprojects.stop_watch

import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class StopWatchService : Service() {

    @Inject lateinit var notificationManager: NotificationManager
    @Inject lateinit var notificationBuilder: NotificationCompat.Builder
    @Inject lateinit var timerNotificator: TimerNotificator

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var timerJob: Job? = null

    suspend fun startTimer() {
        while (true) {
            delay(1000)
            timerNotificator.timer++
            updateNotification()
        }
    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        Log.i(javaClass.simpleName, "RECEIVED ACTION: $action")
        when (action) {
            ACTION_STALE -> {
                onStaleClicked()
            }

            ACTION_RUNNING -> {
                startForegroundService()
                onRunClicked()
            }
        }
        return START_STICKY
    }

    private fun startForegroundService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(1, notificationBuilder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notificationBuilder.build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_NONE)
        } else {
            startForeground(1, notificationBuilder.build())
        }
    }

    private fun updateNotification() {
        val time = "${timerNotificator.hoursSTR}:${timerNotificator.minutesSTR}:${timerNotificator.secondsSTR}"
        notificationManager.notify(1, notificationBuilder.setContentText(time).build())
    }

    private fun onRunClicked() {
        if (timerJob?.isActive == true) return
        timerJob = serviceScope.launch {
            timerNotificator.timer = 0
            startTimer()
        }
    }

    private fun onStaleClicked() {
        timerNotificator.timer = 0
        timerJob?.cancel()
        stopSelf()
    }


    override fun onDestroy() {
        timerJob?.cancel()
        super.onDestroy()
    }

    companion object {

        const val ACTION_STALE = "ACTION_STALE"
        const val ACTION_RUNNING = "ACTION_RUNNING"

        fun start(context: Context) {
            Intent(context, StopWatchService::class.java).let {
                it.action = ACTION_RUNNING
                context.startService(it)
            }
        }

        fun stale(context: Context) {
            Intent(context, StopWatchService::class.java).let {
                it.action = ACTION_STALE
                context.startService(it)
            }
        }

    }

}
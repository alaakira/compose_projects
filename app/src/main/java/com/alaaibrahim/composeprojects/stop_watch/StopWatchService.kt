package com.alaaibrahim.composeprojects.stop_watch

import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Binder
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
    private val binder = StopWatchServiceBinder()

    suspend fun startTimer() {
        while (true) {
            delay(1000)
            timerNotificator.timer++
            updateNotification()
        }
    }

    override fun onBind(p0: Intent?): IBinder {
        return binder
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        Log.i(javaClass.simpleName, "RECEIVED ACTION: $action")
        when (action) {
            ACTION_STALE -> {
                onStaleClicked()
            }

            ACTION_RUNNING -> {
                onRunClicked()
            }
        }
        return START_STICKY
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
        notificationManager.cancel(1)
        stopSelf()
    }


    override fun onDestroy() {
        timerJob?.cancel()
        super.onDestroy()
    }

    companion object {

        const val ACTION_STALE = "ACTION_STALE"
        const val ACTION_RUNNING = "ACTION_RUNNING"

    }

    fun start() {
        onRunClicked()

    }

    fun stale() {
        onStaleClicked()
    }


    inner class StopWatchServiceBinder : Binder() {
        fun getService(): StopWatchService = this@StopWatchService
    }

}
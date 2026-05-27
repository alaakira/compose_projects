package com.alaaibrahim.composeprojects.stop_watch

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun StopWatchScreen(
    modifier: Modifier = Modifier,
    timerNotificator: TimerNotificator = TimerNotificator(),
) {
    val context = LocalContext.current

    // 1. State to hold the service instance
    var stopWatchService by remember { mutableStateOf<StopWatchService?>(null) }

    // 2. Manage the connection lifecycle
    DisposableEffect(context) {
        val intent = Intent(context, StopWatchService::class.java)
        context.startService(intent)
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                val binder = service as StopWatchService.StopWatchServiceBinder
                stopWatchService = binder.getService()
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                stopWatchService = null
            }
        }

        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)

        onDispose {
            context.unbindService(connection)
        }
    }

    val hours = timerNotificator.hours
    val minutes = timerNotificator.minutes
    val seconds = timerNotificator.seconds

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {

        TimeUnitValue(hours.toString().padStart(2, '0'))

        TimeUnitValue(minutes.toString().padStart(2, '0'))

        TimeUnitValue(seconds.toString().padStart(2, '0'))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            ElevatedButton(
                modifier = Modifier,
                onClick = {
                    stopWatchService?.stale()
                }) {
                Text("Stale", textAlign = TextAlign.Center)
            }
            Button(
                modifier = Modifier,
                onClick = {
                    stopWatchService?.start()
                }) {
                Text("Running", Modifier.padding(0.dp))
            }
        }
    }
}

@Composable
fun TimeUnitValue(value: String) {
    AnimatedContent(
        targetState = value,
        transitionSpec = { slideInVertically { it } togetherWith slideOutVertically { -it } }
    ) {
        Text(
            text = it,
            fontSize = MaterialTheme.typography.titleLarge.fontSize
        )
    }
}

@Preview(showBackground = true)
@Composable
fun StopWatchPreview() {
    StopWatchScreen()
}
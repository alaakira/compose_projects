package com.alaaibrahim.composeprojects.stop_watch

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun StopWatchScreen(
    modifier: Modifier = Modifier, timerNotificator: TimerNotificator = TimerNotificator()
) {
    val context = LocalContext.current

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
                    StopWatchService.stale(context)
                }) {
                Text("Stale", textAlign = TextAlign.Center)
            }
            Button(
                modifier = Modifier,
                onClick = {
                    StopWatchService.start(context)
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
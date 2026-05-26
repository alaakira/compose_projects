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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun StopWatchScreen(
    modifier: Modifier = Modifier
) {
    var state by remember { mutableStateOf(StopWatchState.Stale) }
    var timer by remember { mutableIntStateOf(0) }
    LaunchedEffect(state) {
        if (state == StopWatchState.Stale) {
            timer = 0
        }
        while (state != StopWatchState.Stale) {
            delay(1000)
            timer++
        }
    }

    val hours = timer / 3600
    val minutes = (timer % 3600) / 60
    val seconds = timer - (minutes * 60 + hours * 3600)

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
                    state = StopWatchState.Stale
                }) {
                Text("Stale", textAlign = TextAlign.Center)
            }
            Button(
                modifier = Modifier,
                onClick = {
                    state = StopWatchState.Running
                }) {
                Text("Running", Modifier.padding(0.dp))
            }
        }
    }
}

enum class StopWatchState {
    Stale, Running;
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
package com.alaaibrahim.composeprojects.stop_watch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimerNotificator @Inject constructor() {

    var timer by mutableIntStateOf(0)
    val hours
        get() = timer / 3600

    val hoursSTR
        get() = hours.toString().padStart(2, '0')
    val minutes
        get() = (timer % 3600) / 60
    val minutesSTR
        get() = minutes.toString().padStart(2, '0')
    val seconds
        get() = timer - (minutes * 60 + hours * 3600)
    val secondsSTR
        get() = seconds.toString().padStart(2, '0')
}
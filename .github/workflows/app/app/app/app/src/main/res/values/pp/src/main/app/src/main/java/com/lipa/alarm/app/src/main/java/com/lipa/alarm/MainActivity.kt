package com.lipa.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.util.Calendar

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val triggered = intent?.getBooleanExtra("alarm_triggered", false) == true

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    LipaAlarmScreen(
                        alarmTriggered = triggered,
                        onScheduleAlarm = { hour, minute -> scheduleAlarm(this, hour, minute) }
                    )
                }
            }
        }
    }
}

@Composable
private fun LipaAlarmScreen(
    alarmTriggered: Boolean,
    onScheduleAlarm: (Int, Int) -> String
) {
    var hourText by remember { mutableStateOf("06") }
    var minuteText by remember { mutableStateOf("30") }
    var status by remember {
        mutableStateOf(if (alarmTriggered) "Alarm ringing! Wake up." else "Ready")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Lipa Alarm", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = hourText,
                onValueChange = { hourText = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Hour") }
            )
            OutlinedTextField(
                value = minuteText,
                onValueChange = { minuteText = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Minute") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val h = hourText.toIntOrNull()?.coerceIn(0, 23) ?: 6
            val m = minuteText.toIntOrNull()?.coerceIn(0, 59) ?: 0
            status = onScheduleAlarm(h, m)
        }) {
            Text("Set Alarm")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(text = status)
    }
}

private fun scheduleAlarm(context: Context, hour: Int, minute: Int): String {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, AlarmReceiver::class.java)
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        1001,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val target = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        if (before(Calendar.getInstance())) add(Calendar.DAY_OF_YEAR, 1)
    }

    alarmManager.setExactAndAllowWhileIdle(
        AlarmManager.RTC_WAKEUP,
        target.timeInMillis,
        pendingIntent
    )
    return String.format("Alarm set for %02d:%02d", hour, minute)
}

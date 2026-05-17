package com.nammarailu.buddy.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Handle alarm broadcast for wake-up intent
        val stationName = intent.getStringExtra("station_name") ?: return
        val distanceKm = intent.getFloatExtra("distance_km", 0f)

        // The alarm is handled by the LocationAlarmService
        // This receiver is for cases where the alarm needs to be re-triggered
        if (intent.action == "com.nammarailu.buddy.ALARM_TRIGGERED") {
            // Alarm already handled by the service
        }
    }
}

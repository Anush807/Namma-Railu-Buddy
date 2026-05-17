package com.nammarailu.buddy

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

class NammaRailuApp : Application() {

    companion object {
        const val ALARM_CHANNEL_ID = "destination_alarm_channel"
        const val TRACKING_CHANNEL_ID = "location_tracking_channel"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val alarmChannel = NotificationChannel(
                ALARM_CHANNEL_ID,
                "Destination Alarm",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts when you are near your destination station"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
            }

            val trackingChannel = NotificationChannel(
                TRACKING_CHANNEL_ID,
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows when location is being tracked for destination alarm"
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(alarmChannel)
            notificationManager.createNotificationChannel(trackingChannel)
        }
    }
}

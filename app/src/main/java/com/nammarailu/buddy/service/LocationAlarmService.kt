package com.nammarailu.buddy.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.nammarailu.buddy.MainActivity
import com.nammarailu.buddy.NammaRailuApp
import com.nammarailu.buddy.R

class LocationAlarmService : Service() {

    companion object {
        const val TAG = "LocationAlarmService"
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_STATION_NAME = "station_name"
        const val EXTRA_DEST_LAT = "dest_lat"
        const val EXTRA_DEST_LNG = "dest_lng"
        const val EXTRA_RADIUS_KM = "radius_km"
        const val ALARM_NOTIFICATION_ID = 1001
        const val TRACKING_NOTIFICATION_ID = 1002

        private var isRunning = false

        fun isServiceRunning() = isRunning

        fun startAlarm(
            context: Context,
            stationName: String,
            destLat: Double,
            destLng: Double,
            radiusKm: Float = 5f
        ) {
            val intent = Intent(context, LocationAlarmService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_STATION_NAME, stationName)
                putExtra(EXTRA_DEST_LAT, destLat)
                putExtra(EXTRA_DEST_LNG, destLng)
                putExtra(EXTRA_RADIUS_KM, radiusKm)
            }
            context.startForegroundService(intent)
        }

        fun stopAlarm(context: Context) {
            val intent = Intent(context, LocationAlarmService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var destinationLat = 0.0
    private var destinationLng = 0.0
    private var radiusKm = 5f
    private var stationName = ""
    private var alarmTriggered = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                stationName = intent.getStringExtra(EXTRA_STATION_NAME) ?: "Destination"
                destinationLat = intent.getDoubleExtra(EXTRA_DEST_LAT, 0.0)
                destinationLng = intent.getDoubleExtra(EXTRA_DEST_LNG, 0.0)
                radiusKm = intent.getFloatExtra(EXTRA_RADIUS_KM, 5f)
                startTracking()
            }
            ACTION_STOP -> {
                stopTracking()
            }
        }
        return START_STICKY
    }

    private fun startTracking() {
        isRunning = true
        alarmTriggered = false
        startForeground(TRACKING_NOTIFICATION_ID, createTrackingNotification())
        requestLocationUpdates()
    }

    private fun stopTracking() {
        isRunning = false
        try {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        } catch (e: Exception) {
            Log.e(TAG, "Error removing location updates", e)
        }

        // Cancel notifications
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.cancel(ALARM_NOTIFICATION_ID)

        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun requestLocationUpdates() {
        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            10000L // 10 seconds
        ).apply {
            setMinUpdateIntervalMillis(5000L) // 5 seconds
            setMinUpdateDistanceMeters(100f)   // 100 meters
        }.build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { location ->
                    checkProximity(location)
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission not granted", e)
            stopTracking()
        }
    }

    private fun checkProximity(currentLocation: Location) {
        val destLocation = Location("destination").apply {
            latitude = destinationLat
            longitude = destinationLng
        }

        val distanceMeters = currentLocation.distanceTo(destLocation)
        val distanceKm = distanceMeters / 1000f

        Log.d(TAG, "Distance to $stationName: %.2f km".format(distanceKm))

        // Update tracking notification with distance
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(TRACKING_NOTIFICATION_ID, createTrackingNotification(distanceKm))

        if (distanceKm <= radiusKm && !alarmTriggered) {
            alarmTriggered = true
            triggerAlarm(distanceKm)
        }
    }

    private fun triggerAlarm(distanceKm: Float) {
        // Create alarm notification with vibration
        val notificationManager = getSystemService(NotificationManager::class.java)
        val notification = createAlarmNotification(distanceKm)
        notificationManager.notify(ALARM_NOTIFICATION_ID, notification)

        // Vibrate
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val pattern = longArrayOf(0, 1000, 500, 1000, 500, 1000, 500, 1000)
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
        }

        // Send broadcast for UI update
        val broadcastIntent = Intent("com.nammarailu.buddy.ALARM_TRIGGERED").apply {
            putExtra("station_name", stationName)
            putExtra("distance_km", distanceKm)
        }
        sendBroadcast(broadcastIntent)
    }

    private fun createTrackingNotification(distanceKm: Float? = null): Notification {
        val contentText = if (distanceKm != null) {
            "Tracking to $stationName • %.1f km away".format(distanceKm)
        } else {
            "Tracking your location to $stationName..."
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, LocationAlarmService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NammaRailuApp.TRACKING_CHANNEL_ID)
            .setContentTitle("🚂 Destination Alarm Active")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", stopIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createAlarmNotification(distanceKm: Float): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, LocationAlarmService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NammaRailuApp.ALARM_CHANNEL_ID)
            .setContentTitle("🔔 Wake Up! Approaching $stationName")
            .setContentText("You are %.1f km from $stationName. Get ready!".format(distanceKm))
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", stopIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(false)
            .setOngoing(true)
            .setVibrate(longArrayOf(0, 1000, 500, 1000))
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        try {
            if (::locationCallback.isInitialized) {
                fusedLocationClient.removeLocationUpdates(locationCallback)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in onDestroy", e)
        }
    }
}

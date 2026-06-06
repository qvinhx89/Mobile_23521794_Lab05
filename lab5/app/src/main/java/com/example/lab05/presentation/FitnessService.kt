package com.example.lab05.presentation

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.example.lab05.presentation.data.FitnessDatabase
import com.example.lab05.presentation.data.FitnessEntity
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class FitnessService : Service() {

    private val binder = FitnessBinder()
    private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
    private lateinit var database: FitnessDatabase

    var isTracking = false
        private set

    var currentSteps = 0
        private set

    var currentCalories = 0.0
        private set

    var currentScore = 0
        private set

    inner class FitnessBinder : Binder() {
        fun getService(): FitnessService = this@FitnessService
    }

    override fun onCreate() {
        super.onCreate()
        database = FitnessDatabase.getDatabase(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TRACKING -> startTracking()
            ACTION_STOP_TRACKING -> stopTracking()
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    private fun startTracking() {
        if (isTracking) return
        isTracking = true

        startForeground(AppConstants.FOREGROUND_NOTIFICATION_ID, buildNotification())

        serviceScope.launch {
            restoreLatestSnapshot()

            while (isTracking) {
                currentSteps += nextStepBurst()
                calculateFitnessData()

                val snapshot = FitnessEntity(
                    steps = currentSteps,
                    calories = currentCalories,
                    score = currentScore,
                    badge = AppConstants.badgeFor(currentSteps)
                )

                database.fitnessDao().insertFitnessData(snapshot)
                sendProgressToWearFace(snapshot)
                refreshNotification()

                delay(TRACKING_INTERVAL_MS)
            }
        }
    }

    private suspend fun restoreLatestSnapshot() {
        val latest = database.fitnessDao().getLatestFitnessDataSync() ?: return
        currentSteps = latest.steps
        currentCalories = latest.calories
        currentScore = latest.score
    }

    private fun stopTracking() {
        isTracking = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun calculateFitnessData() {
        val result = CalculationAsyncTask().execute(currentSteps).get()
        currentCalories = result.first
        currentScore = result.second
    }

    private fun nextStepBurst(): Int {
        val cadenceBonus = if (currentSteps % 5 == 0) 7 else 0
        return (8..24).random() + cadenceBonus
    }

    private fun refreshNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(AppConstants.FOREGROUND_NOTIFICATION_ID, buildNotification())
    }

    private fun sendProgressToWearFace(entity: FitnessEntity) {
        val payload = listOf(
            entity.steps.toString(),
            "%.2f".format(entity.calories),
            entity.score.toString(),
            entity.badge
        ).joinToString(separator = "|").toByteArray()

        val nodeClient = Wearable.getNodeClient(applicationContext)
        val messageClient = Wearable.getMessageClient(applicationContext)

        nodeClient.connectedNodes.addOnSuccessListener { nodes ->
            nodes.forEach { node ->
                messageClient.sendMessage(node.id, AppConstants.WEAR_MESSAGE_PATH, payload)
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                AppConstants.NOTIFICATION_CHANNEL_ID,
                AppConstants.NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val badge = AppConstants.badgeFor(currentSteps)
        val quote = AppConstants.quoteFor(currentSteps)
        val detailText = "$currentSteps steps, %.1f kcal, $currentScore pts. $quote".format(currentCalories)

        return NotificationCompat.Builder(this, AppConstants.NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Trail Quest: $badge")
            .setContentText("$currentSteps steps | $currentScore pts")
            .setStyle(NotificationCompat.BigTextStyle().bigText(detailText))
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    companion object {
        const val ACTION_START_TRACKING = "com.example.lab05.action.START_TRAIL_TRACKING"
        const val ACTION_STOP_TRACKING = "com.example.lab05.action.STOP_TRAIL_TRACKING"
        private const val TRACKING_INTERVAL_MS = 1500L
    }
}

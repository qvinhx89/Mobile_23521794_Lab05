package com.example.lab05.presentation

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.Button
import androidx.wear.compose.material3.ButtonDefaults
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.example.lab05.presentation.theme.Lab05Theme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var fitnessService: FitnessService? = null
    private var isBound by mutableStateOf(false)

    private var steps by mutableStateOf(0)
    private var calories by mutableStateOf(0.0)
    private var score by mutableStateOf(0)
    private var isTracking by mutableStateOf(false)
    private var aiTip by mutableStateOf("Tap Coach when you want a short plan.")

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as FitnessService.FitnessBinder
            fitnessService = binder.getService()
            isBound = true
            isTracking = fitnessService?.isTracking ?: false
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
            fitnessService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearApp(
                steps = steps,
                calories = calories,
                score = score,
                isTracking = isTracking,
                aiTip = aiTip,
                onStart = {
                    val intent = Intent(this, FitnessService::class.java).apply {
                        action = FitnessService.ACTION_START_TRACKING
                    }
                    startForegroundService(intent)
                    isTracking = true
                },
                onStop = {
                    val intent = Intent(this, FitnessService::class.java).apply {
                        action = FitnessService.ACTION_STOP_TRACKING
                    }
                    startService(intent)
                    isTracking = false
                },
                onGetTip = {
                    generateTip()
                }
            )
        }

        lifecycleScope.launch {
            while (true) {
                if (isBound && fitnessService != null) {
                    steps = fitnessService!!.currentSteps
                    calories = fitnessService!!.currentCalories
                    score = fitnessService!!.currentScore
                    isTracking = fitnessService!!.isTracking
                }
                delay(1000)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Intent(this, FitnessService::class.java).also { intent ->
            bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
    }

    private fun generateTip() {
        lifecycleScope.launch {
            aiTip = "Dang hoi AI..."
            aiTip = AiHelper().getMotivationAndSuggestion(steps, calories, score)
        }
    }
}

@Composable
fun WearApp(
    steps: Int,
    calories: Double,
    score: Int,
    isTracking: Boolean,
    aiTip: String,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onGetTip: () -> Unit
) {
    val progress = (steps.toFloat() / AppConstants.STEP_GOAL).coerceIn(0f, 1f)
    val badge = AppConstants.badgeFor(steps)
    val remainingSteps = (AppConstants.STEP_GOAL - steps).coerceAtLeast(0)

    Lab05Theme {
        AppScaffold {
            val listState = androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState()

            ScreenScaffold(
                scrollState = listState,
            ) { contentPadding ->
                androidx.wear.compose.foundation.lazy.TransformingLazyColumn(
                    contentPadding = contentPadding,
                    state = listState,
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Trail Quest", style = MaterialTheme.typography.titleMedium)
                            Text(
                                badge,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Box(contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.size(84.dp),
                                    strokeWidth = 7.dp
                                )
                                Text(
                                    text = "${(progress * 100).toInt()}%",
                                    style = MaterialTheme.typography.titleSmall
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "$steps steps",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Text(
                                text = "$remainingSteps left to summit",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "%.1f kcal | %d trail pts".format(calories, score),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            if (!isTracking) {
                                Button(onClick = onStart) {
                                    Text("Begin")
                                }
                            } else {
                                Button(
                                    onClick = onStop,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Text("Pause")
                                }
                            }
                        }
                    }

                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp, bottom = 48.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Button(
                                onClick = onGetTip,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Coach")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = aiTip,
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

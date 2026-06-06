package com.example.lab05.presentation

import android.os.AsyncTask

@Suppress("DEPRECATION")
class CalculationAsyncTask : AsyncTask<Int, Void, Pair<Double, Int>>() {
    override fun doInBackground(vararg params: Int?): Pair<Double, Int> {
        val steps = params.firstOrNull() ?: 0
        val calories = steps * AppConstants.CALORIE_PER_STEP
        val trailPoints = steps / AppConstants.SCORE_STEP_DIVISOR
        return Pair(calories, trailPoints)
    }
}

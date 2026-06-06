package com.example.lab05.presentation.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fitness_table")
data class FitnessEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val steps: Int = 0,
    val calories: Double = 0.0,
    val score: Int = 0,
    val badge: String = ""
)

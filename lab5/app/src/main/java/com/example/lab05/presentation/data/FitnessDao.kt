package com.example.lab05.presentation.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {
    @Query("SELECT * FROM fitness_table ORDER BY id DESC LIMIT 1")
    fun getLatestFitnessData(): Flow<FitnessEntity?>

    @Query("SELECT * FROM fitness_table ORDER BY id DESC LIMIT 1")
    suspend fun getLatestFitnessDataSync(): FitnessEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFitnessData(fitnessEntity: FitnessEntity): Long
}

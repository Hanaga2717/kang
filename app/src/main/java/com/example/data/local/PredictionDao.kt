package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.MatchPrediction
import kotlinx.coroutines.flow.Flow

@Dao
interface PredictionDao {
    @Query("SELECT * FROM predictions ORDER BY timestamp DESC")
    fun getAllPredictions(): Flow<List<MatchPrediction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrediction(prediction: MatchPrediction): Long

    @Query("DELETE FROM predictions WHERE id = :id")
    suspend fun deletePredictionById(id: Long)

    @Query("DELETE FROM predictions")
    suspend fun clearAllPredictions()
}

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

@JsonClass(generateAdapter = true)
data class HeadToHead(
    val homeWins: Int,
    val awayWins: Int,
    val draws: Int,
    val lastFiveMeetings: String
)

@JsonClass(generateAdapter = true)
data class SourcePrediction(
    val siteName: String,
    val prediction: String,
    val scorePrediction: String,
    val confidencePercent: Int,
    val keyFactor: String
)

@JsonClass(generateAdapter = true)
data class AiVerdict(
    val dominantPrediction: String,
    val overallChanceHomePercent: Int,
    val overallChanceAwayPercent: Int,
    val overallChanceDrawPercent: Int,
    val confidenceRating: String, // High, Medium, Low
    val keyReason_th: String,
    val scoreRecommendation: String
)

@Entity(tableName = "predictions")
data class MatchPrediction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val homeTeam: String,
    val awayTeam: String,
    val league: String,
    val matchAnalysis: String,
    val timestamp: Long = System.currentTimeMillis(),
    val headToHeadJson: String,
    val sourcesJson: String,
    val aiVerdictJson: String
) {
    // Utility helpers for accessing parsed JSON values without TypeConverters clutter
    fun getHeadToHead(moshi: Moshi = defaultMoshi): HeadToHead? {
        return try {
            moshi.adapter(HeadToHead::class.java).fromJson(headToHeadJson)
        } catch (e: Exception) {
            null
        }
    }

    fun getSources(moshi: Moshi = defaultMoshi): List<SourcePrediction> {
        return try {
            val type = Types.newParameterizedType(List::class.java, SourcePrediction::class.java)
            moshi.adapter<List<SourcePrediction>>(type).fromJson(sourcesJson) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun getAiVerdict(moshi: Moshi = defaultMoshi): AiVerdict? {
        return try {
            moshi.adapter(AiVerdict::class.java).fromJson(aiVerdictJson)
        } catch (e: Exception) {
            null
        }
    }

    companion object {
        private val defaultMoshi = Moshi.Builder().build()
    }
}

// Wrapper class for direct deserialization from Gemini payload
@JsonClass(generateAdapter = true)
data class GeminiPredictionPayload(
    val homeTeam: String,
    val awayTeam: String,
    val league: String,
    val matchAnalysis: String,
    val headToHead: HeadToHead,
    val sources: List<SourcePrediction>,
    val aiVerdict: AiVerdict
)

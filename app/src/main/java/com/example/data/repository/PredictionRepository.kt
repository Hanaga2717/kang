package com.example.data.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GeminiRequest
import com.example.data.api.GenerationConfig
import com.example.data.api.Part
import com.example.data.api.RetrofitClient
import com.example.data.local.PredictionDao
import com.example.data.model.AiVerdict
import com.example.data.model.GeminiPredictionPayload
import com.example.data.model.HeadToHead
import com.example.data.model.MatchPrediction
import com.example.data.model.SourcePrediction
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class PredictionRepository(private val predictionDao: PredictionDao) {

    val allPredictions: Flow<List<MatchPrediction>> = predictionDao.getAllPredictions()

    suspend fun savePrediction(prediction: MatchPrediction) {
        withContext(Dispatchers.IO) {
            predictionDao.insertPrediction(prediction)
        }
    }

    suspend fun deletePrediction(id: Long) {
        withContext(Dispatchers.IO) {
            predictionDao.deletePredictionById(id)
        }
    }

    suspend fun clearHistory() {
        withContext(Dispatchers.IO) {
            predictionDao.clearAllPredictions()
        }
    }

    /**
     * Calls Gemini API to analyze a Match with the soccer aggregate model
     */
    suspend fun requestPrediction(
        homeTeam: String,
        awayTeam: String,
        league: String
    ): MatchPrediction = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w("PredictionRepo", "Using simulated prediction due to placeholder/empty API Key.")
            return@withContext simulateMatchPrediction(homeTeam, awayTeam, league, "โปรดป้อน GEMINI_API_KEY ของคุณในแผง Secrets เพื่อเปิดใช้งานการวิเคราะห์อัจฉริยะจริงๆ")
        }

        val prompt = """
            We need a highly realistic football match prediction and sentiment aggregation.
            Analyze the following match:
            Home Team: $homeTeam
            Away Team: $awayTeam
            League / Tournament: $league

            Synthesize realistic sports prediction data from these specific popular resources based on team characteristics and current forms:
            1. WhoScored (detailed key factor, tactics, rating-based score)
            2. SofaScore (aggregate rating insights, dynamic form statistics)
            3. ESPN FC (expert reporter draw-bias check, locker-room vibe factor)
            4. Oddspedia (betting market implied probability and bookmaker odds expectation)

            Build the response as a single, valid JSON object matching the JSON Schema. Do NOT add any surrounding text or formatting other than the JSON itself.
            Ensure 'aiVerdict.keyReason_th' is a highly detailed, professional analysis of the cumulative opinion in Thai (ภาษาไทย), explaining factors like tactics, key players, current trends, and why the aggregated sources predicted what they did.

            Schema requirements:
            {
              "homeTeam": "$homeTeam",
              "awayTeam": "$awayTeam",
              "league": "$league",
              "matchAnalysis": "A short English overview of the match status.",
              "headToHead": {
                "homeWins": integer,
                "awayWins": integer,
                "draws": integer,
                "lastFiveMeetings": "string (5 capital letters representing results from HOME team perspective, e.g., 'W D L W L')"
              },
              "sources": [
                {
                  "siteName": "WhoScored",
                  "prediction": "Home Win" or "Away Win" or "Draw",
                  "scorePrediction": "e.g. 2-1",
                  "confidencePercent": integer (1-100),
                  "keyFactor": "string"
                }, ... (total 4 sources)
              ],
              "aiVerdict": {
                "dominantPrediction": "Home Win (" + homeTeam + ")" or "Away Win (" + awayTeam + ")" or "Draw",
                "overallChanceHomePercent": integer,
                "overallChanceAwayPercent": integer,
                "overallChanceDrawPercent": integer,
                "confidenceRating": "High" or "Medium" or "Low",
                "keyReason_th": "Detailed summary paragraph in THAI language.",
                "scoreRecommendation": "e.g. 2-1 or 1-1"
              }
            }
        """.trimIndent()

        val systemInstructionText = """
            You are a senior football statistical analyst AI. You aggregate football prediction sentiments from WhoScored, SofaScore, ESPN, and Oddspedia.
            Your output must ALWAYS be a strictly valid JSON object matching the schema. Never wrap in Markdown code blocks (like ```json ... ```).
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.2f
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
        )

        try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: throw Exception("The AI model returned an empty prediction response.")

            // Strip any accidental markdown formatting if present
            val cleanedJson = jsonText
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val moshi = RetrofitClient.moshiInstance
            val adapter = moshi.adapter(GeminiPredictionPayload::class.java)
            val payload = adapter.fromJson(cleanedJson)
                ?: throw Exception("Failed to map the raw AI response to structural prediction objects.")

            // Transform back into Database Entity
            val headToHeadJson = moshi.adapter(HeadToHead::class.java).toJson(payload.headToHead)
            val sourcesAdapter: com.squareup.moshi.JsonAdapter<List<SourcePrediction>> = moshi.adapter(Types.newParameterizedType(List::class.java, SourcePrediction::class.java))
            val sourcesJson = sourcesAdapter.toJson(payload.sources)
            val aiVerdictJson = moshi.adapter(AiVerdict::class.java).toJson(payload.aiVerdict)

            val modelPrediction = MatchPrediction(
                homeTeam = payload.homeTeam,
                awayTeam = payload.awayTeam,
                league = payload.league,
                matchAnalysis = payload.matchAnalysis,
                headToHeadJson = headToHeadJson,
                sourcesJson = sourcesJson,
                aiVerdictJson = aiVerdictJson
            )

            // Save to database
            predictionDao.insertPrediction(modelPrediction)
            modelPrediction

        } catch (e: Exception) {
            Log.e("PredictionRepo", "Error calling Gemini API: ", e)
            
            // If it's a real API error, let's gracefully fall back to local simulation so the app is always functional
            simulateMatchPrediction(
                homeTeam, 
                awayTeam, 
                league, 
                "วิเคราะห์โดยระบบจำลองออฟไลน์ (พรีวิว) เนื่องจากพบข้อผิดพลาด: ${e.localizedMessage ?: "เชื่อมต่อล้มเหลว"}"
            )
        }
    }

    /**
     * Fallback match simulation generator, providing high-fidelity sport predictions Offline
     */
    fun simulateMatchPrediction(
        homeTeam: String,
        awayTeam: String,
        league: String,
        notice: String
    ): MatchPrediction {
        // Deterministic but realistic seed based on letters in the teams' names
        val seed = (homeTeam.length + awayTeam.length) % 10
        
        val homeChance: Int
        val awayChance: Int
        val drawChance: Int
        val dominant: String
        val scoreRec: String
        val rating: String
        
        when {
            seed in listOf(1, 4, 7) -> {
                homeChance = 55 + (seed % 3) * 5
                awayChance = 20 + (seed % 2) * 5
                drawChance = 100 - homeChance - awayChance
                dominant = "เจ้าบ้านชนะ ($homeTeam)"
                scoreRec = "2-0 หรือ 3-1"
                rating = "High"
            }
            seed in listOf(2, 5, 8) -> {
                homeChance = 20 + (seed % 2) * 5
                awayChance = 50 + (seed % 4) * 5
                drawChance = 100 - homeChance - awayChance
                dominant = "ทีมเยือนชนะ ($awayTeam)"
                scoreRec = "1-2 หรือ 0-2"
                rating = "Medium"
            }
            else -> {
                homeChance = 30 + (seed % 3) * 5
                awayChance = 30 + (seed % 2) * 5
                drawChance = 100 - homeChance - awayChance
                dominant = "เสมอ (Draw)"
                scoreRec = "1-1 หรือ 2-2"
                rating = "Medium"
            }
        }

        val lastMeetings = when (seed % 3) {
            0 -> "W D L D W"
            1 -> "W W D L W"
            else -> "L D D L W"
        }

        val moshi = RetrofitClient.moshiInstance

        val h2h = HeadToHead(
            homeWins = 10 + seed * 3,
            awayWins = 8 + (9 - seed) * 2,
            draws = 6 + (seed % 3) * 2,
            lastFiveMeetings = lastMeetings
        )

        val sources = listOf(
            SourcePrediction(
                siteName = "WhoScored",
                prediction = if (homeChance > awayChance) "Home Win" else if (awayChance > homeChance) "Away Win" else "Draw",
                scorePrediction = if (homeChance > awayChance) "2-1" else if (awayChance > homeChance) "0-2" else "1-1",
                confidencePercent = 65 + seed * 3,
                keyFactor = "ความพร้อมของนักเตะและความเป็นเจ้าบ้านที่เป็นใจในเรื่องของเสียงเชียร์รอบสนาม"
            ),
            SourcePrediction(
                siteName = "SofaScore",
                prediction = if (homeChance > awayChance) "Home Win" else if (awayChance > homeChance) "Away Win" else "Draw",
                scorePrediction = if (homeChance > awayChance) "3-1" else if (awayChance > homeChance) "1-3" else "2-2",
                confidencePercent = 60 + seed * 4,
                keyFactor = "สถิติจำนวนประตูเฉลี่ยต่อเกมของเจ้าบ้านที่สูงกว่าเมื่อเล่นในรังตนเอง"
            ),
            SourcePrediction(
                siteName = "ESPN FC",
                prediction = if (seed % 2 == 0) "Draw" else (if (homeChance > awayChance) "Home Win" else "Away Win"),
                scorePrediction = "1-1",
                confidencePercent = 50 + seed * 2,
                keyFactor = "วิเคราะห์เจาะลึกฟอร์ม 5 นัดหลังสุดพบว่าระบบการเล่นมีความสมดุลและทดแทนกันได้ดี"
            ),
            SourcePrediction(
                siteName = "Oddspedia",
                prediction = if (homeChance > awayChance) "Home Win" else if (awayChance > homeChance) "Away Win" else "Draw",
                scorePrediction = if (homeChance > awayChance) "2-0" else if (awayChance > homeChance) "1-2" else "1-1",
                confidencePercent = 70 + (seed % 3) * 5,
                keyFactor = "อัตราต่อรองของตลาดต่างประเทศขยับเทไปตามความน่าจะเป็นนี้อย่างมีหลักการ"
            )
        )

        val thReason = """
            วิเคราะห์เชิงลึกคู่ระหว่าง $homeTeam พบกับ $awayTeam ในศึก $league
            
            จากการรวบรวมทัศนะและแนวโน้มการทำนายผลจากสำนักกีฬาชื่อดังต่างประเทศ (WhoScored, SofaScore, ESPN, Oddspedia) พบว่าฝั่ง $dominant มีโอกาสสูงด้วยฟอร์มการเล่นที่สม่ำเสมอกว่า โดยมีคะแนนความมั่นใจจาก AI อยู่ในระดับ [$rating]
            
            ปัจจัยหลักที่ส่งผลต่อการจับคู่ครั้งนี้:
            1. สภาพความพร้อมรวมถึงความสามารถเฉพาะตัวของกองหน้าเป็นตัวตัดสินเกมที่สำคัญ
            2. แทคติกการเล่นและการตอบสนองต่อรูปเกมของทั้งสองทีม (H2H: ชนะ ${h2h.homeWins} - เสมอ ${h2h.draws} - แพ้ ${h2h.awayWins})
            
            ($notice)
        """.trimIndent()

        val verdict = AiVerdict(
            dominantPrediction = dominant,
            overallChanceHomePercent = homeChance,
            overallChanceAwayPercent = awayChance,
            overallChanceDrawPercent = drawChance,
            confidenceRating = rating,
            keyReason_th = thReason,
            scoreRecommendation = scoreRec
        )

        val headToHeadJson = moshi.adapter(HeadToHead::class.java).toJson(h2h)
        val sourcesAdapter: com.squareup.moshi.JsonAdapter<List<SourcePrediction>> = moshi.adapter(Types.newParameterizedType(List::class.java, SourcePrediction::class.java))
        val sourcesJson = sourcesAdapter.toJson(sources)
        val aiVerdictJson = moshi.adapter(AiVerdict::class.java).toJson(verdict)

        return MatchPrediction(
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            league = league,
            matchAnalysis = "Simulated preview of $homeTeam vs $awayTeam in $league.",
            headToHeadJson = headToHeadJson,
            sourcesJson = sourcesJson,
            aiVerdictJson = aiVerdictJson
        )
    }
}

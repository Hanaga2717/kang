package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.MatchPrediction
import com.example.data.repository.PredictionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PredictionViewModel(private val repository: PredictionRepository) : ViewModel() {

    // Reactive list of previously analyzed predictions stored in DB
    val savedPredictions: StateFlow<List<MatchPrediction>> = repository.allPredictions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Form Fields
    val homeTeamInput = MutableStateFlow("")
    val awayTeamInput = MutableStateFlow("")
    val leagueInput = MutableStateFlow("Premier League")

    // UI Loading and Interaction State
    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // Screen Management (Views structure: Dashboard vs Detail)
    private val _selectedPrediction = MutableStateFlow<MatchPrediction?>(null)
    val selectedPrediction: StateFlow<MatchPrediction?> = _selectedPrediction.asStateFlow()

    private val _activeTab = MutableStateFlow(0) // 0: Analyze Match, 1: History
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    // Suggested popular matches for users to fast-test the AI
    val suggestedMatches = listOf(
        SuggestedMatch("Manchester City", "Real Madrid", "Champions League"),
        SuggestedMatch("Liverpool", "Chelsea", "Premier League"),
        SuggestedMatch("Real Madrid", "Barcelona", "La Liga"),
        SuggestedMatch("Bayern Munich", "Dortmund", "Bundesliga"),
        SuggestedMatch("Arsenal", "Manchester United", "Premier League"),
        SuggestedMatch("Paris SG", "AC Milan", "Champions League")
    )

    fun onTabChanged(index: Int) {
        _activeTab.value = index
    }

    fun selectPrediction(prediction: MatchPrediction?) {
        _selectedPrediction.value = prediction
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun setInputs(home: String, away: String, league: String) {
        homeTeamInput.value = home
        awayTeamInput.value = away
        leagueInput.value = league
    }

    fun analyzeAndPredict() {
        val home = homeTeamInput.value.trim()
        val away = awayTeamInput.value.trim()
        val league = leagueInput.value.trim()

        if (home.isEmpty() || away.isEmpty()) {
            _errorMessage.value = "กรุณากรอกชื่อสโมสรฟุตบอลเจ้าบ้านและทีมเยือนก่อนดำเนินวิเคราะห์"
            return
        }

        if (home.equals(away, ignoreCase = true)) {
            _errorMessage.value = "ทีมเหย้าและทีมเยือนไม่สามารถเป็นสโมสรเดียวกันได้"
            return
        }

        viewModelScope.launch {
            _isAnalyzing.value = true
            _errorMessage.value = null
            try {
                // Call prediction logic which fetches from Gemini API or falls back elegantly
                val result = repository.requestPrediction(home, away, league)
                // Set the newly analyzed prediction to view immediately in details
                _selectedPrediction.value = result
                // Auto reset fields on successful completion
                homeTeamInput.value = ""
                awayTeamInput.value = ""
            } catch (e: Exception) {
                _errorMessage.value = "พบข้อผิดพลาดระหว่างวิเคราะห์: ${e.localizedMessage}"
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun deleteSavedPrediction(id: Long) {
        viewModelScope.launch {
            repository.deletePrediction(id)
            if (_selectedPrediction.value?.id == id) {
                _selectedPrediction.value = null
            }
        }
    }

    fun forceClearAllHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _selectedPrediction.value = null
        }
    }
}

data class SuggestedMatch(
    val homeTeam: String,
    val awayTeam: String,
    val league: String
)

// Viewmodel Factory used to inject the Room repository safely
class PredictionViewModelFactory(private val repository: PredictionRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PredictionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PredictionViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

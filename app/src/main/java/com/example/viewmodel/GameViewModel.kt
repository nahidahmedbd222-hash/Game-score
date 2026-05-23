package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CompletedGame
import com.example.data.GameRepository
import com.example.utils.SoundHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GameState {
    SETUP,
    ACTIVE,
    GAME_OVER
}

data class PlayerState(
    val id: Int,
    val name: String,
    val emoji: String,
    val colorHex: String,
    val cumulativeScore: Int = 0,
    val scoreHistory: List<Int> = emptyList()
)

data class GameOverDetails(
    val winner1Name: String,
    val winner1Score: Int,
    val winner2Name: String,
    val winner2Score: Int,
    val loser1Name: String,
    val loser1Score: Int,
    val loser2Name: String,
    val loser2Score: Int,
    val summary: String
)

class GameViewModel(private val repository: GameRepository) : ViewModel() {

    // Theme mode state: true = Dark Theme, false = Light Theme, null = system standard theme
    private val _themeOverride = MutableStateFlow<Boolean?>(null)
    val themeOverride: StateFlow<Boolean?> = _themeOverride.asStateFlow()

    fun toggleTheme(systemDark: Boolean) {
        val current = _themeOverride.value ?: systemDark
        _themeOverride.value = !current
    }

    private val _gameState = MutableStateFlow(GameState.SETUP)
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // 4 players setup
    private val _players = MutableStateFlow(
        listOf(
            PlayerState(1, "Player 1", "🎲", "#3D85C6"), // Custom Blue
            PlayerState(2, "Player 2", "🎯", "#27AE60"), // Custom Green
            PlayerState(3, "Player 3", "🏆", "#E06666"), // Custom Sunset Red
            PlayerState(4, "Player 4", "🧩", "#F1C232")  // Custom Amber-Yellow
        )
    )
    val players: StateFlow<List<PlayerState>> = _players.asStateFlow()

    // Active score inputs for current round (strings typed into text fields)
    private val _scoreInputs = MutableStateFlow(listOf("", "", "", ""))
    val scoreInputs: StateFlow<List<String>> = _scoreInputs.asStateFlow()

    // Cumulative round scores historical details
    private val _roundsHistory = MutableStateFlow<List<List<Int>>>(emptyList())
    val roundsHistory: StateFlow<List<List<Int>>> = _roundsHistory.asStateFlow()

    private val _gameOverDetails = MutableStateFlow<GameOverDetails?>(null)
    val gameOverDetails: StateFlow<GameOverDetails?> = _gameOverDetails.asStateFlow()

    // Database game history
    val gameHistory: StateFlow<List<CompletedGame>> = repository.allCompletedGames
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun updatePlayerName(index: Int, newName: String) {
        val updated = _players.value.toMutableList()
        if (index in updated.indices) {
            updated[index] = updated[index].copy(name = newName)
            _players.value = updated
        }
    }

    fun updatePlayerEmoji(index: Int, newEmoji: String) {
        val updated = _players.value.toMutableList()
        if (index in updated.indices) {
            updated[index] = updated[index].copy(emoji = newEmoji)
            _players.value = updated
        }
    }

    fun updateScoreInput(index: Int, scoreText: String) {
        val updated = _scoreInputs.value.toMutableList()
        if (index in updated.indices) {
            // Allow negative scores or clean digits
            val filtered = scoreText.filterIndexed { idx, char ->
                char.isDigit() || (char == '-' && idx == 0)
            }
            updated[index] = filtered
            _scoreInputs.value = updated
        }
    }

    fun startGame() {
        _roundsHistory.value = emptyList()
        _scoreInputs.value = listOf("", "", "", "")
        updatePlayerCalculatedScores()
        _gameState.value = GameState.ACTIVE
    }

    fun submitRound() {
        val inputs = _scoreInputs.value
        val roundPoints = inputs.map { it.toIntOrNull() ?: 0 }

        // Add to history
        val newHistory = _roundsHistory.value.toMutableList()
        newHistory.add(roundPoints)
        _roundsHistory.value = newHistory

        // Clear round input buffers
        _scoreInputs.value = listOf("", "", "", "")

        // Recalculate
        updatePlayerCalculatedScores()

        // Sound effect
        SoundHelper.playScoreAdded()

        // Check if game has ended
        val playersWithCombinedScores = _players.value
        val ended = playersWithCombinedScores.any { it.cumulativeScore >= 100 }

        if (ended) {
            endGame()
        }
    }

    fun undoLastRound() {
        if (_roundsHistory.value.isNotEmpty()) {
            val newHistory = _roundsHistory.value.toMutableList()
            newHistory.removeAt(newHistory.lastIndex)
            _roundsHistory.value = newHistory

            // Recalculate scores
            updatePlayerCalculatedScores()

            // Play undo sound
            SoundHelper.playUndo()
        }
    }

    private fun updatePlayerCalculatedScores() {
        val currentRounds = _roundsHistory.value
        val currentPlayers = _players.value

        val updatedPlayers = currentPlayers.mapIndexed { index, player ->
            val history = currentRounds.map { it[index] }
            val total = history.sum()
            player.copy(cumulativeScore = total, scoreHistory = history)
        }
        _players.value = updatedPlayers
    }

    private fun endGame() {
        val currentPlayers = _players.value
        // Sort ascending because lower scores are Winners in standard 4-player point games (like Hearts/Golf),
        // and the user specifically requested: "The 2 players with the highest scores will be marked as 'Losers'.
        // The 2 players with the lowest scores will be marked as 'Winners'."
        val sortedList = currentPlayers.sortedBy { it.cumulativeScore }

        val winner1 = sortedList[0]
        val winner2 = sortedList[1]
        val loser1 = sortedList[2]
        val loser2 = sortedList[3]

        val summaryText = "A thrilling match! ${winner1.name} dominated the table with only ${winner1.cumulativeScore} total points, closely followed by ${winner2.name} at ${winner2.cumulativeScore} points. On the other hand, ${loser2.name} finished with ${loser2.cumulativeScore} points, triggering game over!"

        val details = GameOverDetails(
            winner1Name = winner1.name,
            winner1Score = winner1.cumulativeScore,
            winner2Name = winner2.name,
            winner2Score = winner2.cumulativeScore,
            loser1Name = loser1.name,
            loser1Score = loser1.cumulativeScore,
            loser2Name = loser2.name,
            loser2Score = loser2.cumulativeScore,
            summary = summaryText
        )
        _gameOverDetails.value = details
        _gameState.value = GameState.GAME_OVER

        SoundHelper.playGameOverMelody()

        // Save Completed Game records in SQLite
        viewModelScope.launch {
            val completedGame = CompletedGame(
                player1Name = currentPlayers[0].name, player1Score = currentPlayers[0].cumulativeScore,
                player2Name = currentPlayers[1].name, player2Score = currentPlayers[1].cumulativeScore,
                player3Name = currentPlayers[2].name, player3Score = currentPlayers[2].cumulativeScore,
                player4Name = currentPlayers[3].name, player4Score = currentPlayers[3].cumulativeScore,
                winnersText = "${winner1.name} (${winner1.cumulativeScore}), ${winner2.name} (${winner2.cumulativeScore})",
                losersText = "${loser2.name} (${loser2.cumulativeScore}), ${loser1.name} (${loser1.cumulativeScore})"
            )
            repository.insert(completedGame)
        }
    }

    fun startNewGame() {
        _gameState.value = GameState.SETUP
        _roundsHistory.value = emptyList()
        _scoreInputs.value = listOf("", "", "", "")
        updatePlayerCalculatedScores()
    }

    fun resetHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}

class GameViewModelFactory(private val repository: GameRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

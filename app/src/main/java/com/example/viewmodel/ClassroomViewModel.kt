package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClassroomProgressRepository
import com.example.data.LevelProgress
import com.example.data.PlayerProfile
import com.example.data.UiState
import com.example.game.ClassroomLevel
import com.example.game.ClassroomLevelsCatalog
import com.example.game.StudentProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class GameOutcome {
    WON,
    TIME_UP,
    OUT_OF_HEARTS,
}

data class GameplayUiState(
    val level: ClassroomLevel,
    val timeLeftSeconds: Int,
    val heartsRemaining: Int,
    val selectedStudentId: String? = null,
    val inspectedStudentIds: Set<String> = emptySet(),
    val clearedStudentIds: Set<String> = emptySet(),
    val wrongAccusedIds: Set<String> = emptySet(),
    val hintUsed: Boolean = false,
    val feedbackBanner: String? = null,
    val outcome: GameOutcome? = null,
    val earnedStars: Int = 0,
    val earnedScore: Int = 0,
    val isSavingResult: Boolean = false,
    val saveErrorMessage: String? = null,
) {
    val selectedStudent: StudentProfile?
        get() = level.students.firstOrNull { it.id == selectedStudentId }

    val culprit: StudentProfile
        get() = level.students.first { it.isCulprit }
}

class ClassroomViewModel(
    private val repository: ClassroomProgressRepository,
    private val currentUserId: String,
    private val displayName: String,
) : ViewModel() {

    val profileState: StateFlow<UiState<PlayerProfile?>> =
        repository.observeProfile(currentUserId)
            .map<PlayerProfile?, UiState<PlayerProfile?>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing profile", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل ملف الأستاذ"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val levelsState: StateFlow<UiState<List<LevelProgress>>> =
        repository.observeLevels(currentUserId)
            .map<List<LevelProgress>, UiState<List<LevelProgress>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing levels", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل المراحل المحفوظة"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private val _gameplayState = MutableStateFlow<GameplayUiState?>(null)
    val gameplayState: StateFlow<GameplayUiState?> = _gameplayState.asStateFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, displayName)
        }
    }

    fun startLevel(levelNumber: Int) {
        timerJob?.cancel()
        val level = ClassroomLevelsCatalog.getLevel(levelNumber)
        _gameplayState.value = GameplayUiState(
            level = level,
            timeLeftSeconds = level.timeLimitSeconds,
            heartsRemaining = level.maxMistakes,
        )
        startCountdownTimer()
    }

    fun exitLevel() {
        timerJob?.cancel()
        timerJob = null
        _gameplayState.value = null
    }

    fun selectStudent(studentId: String) {
        _gameplayState.update { state ->
            if (state == null || state.outcome != null) return@update state
            if (studentId in state.wrongAccusedIds) return@update state
            state.copy(
                selectedStudentId = studentId,
                inspectedStudentIds = state.inspectedStudentIds + studentId,
                feedbackBanner = null,
            )
        }
    }

    fun dismissStudentSheet() {
        _gameplayState.update { it?.copy(selectedStudentId = null) }
    }

    fun toggleClearStudent(studentId: String) {
        _gameplayState.update { state ->
            if (state == null || state.outcome != null) return@update state
            val updatedCleared = if (studentId in state.clearedStudentIds) {
                state.clearedStudentIds - studentId
            } else {
                state.clearedStudentIds + studentId
            }
            state.copy(
                clearedStudentIds = updatedCleared,
                selectedStudentId = null,
            )
        }
    }

    fun useHint() {
        _gameplayState.update { state ->
            if (state == null || state.outcome != null || state.hintUsed) return@update state
            val candidates = state.level.students.filter {
                !it.isCulprit &&
                    it.id !in state.clearedStudentIds &&
                    it.id !in state.wrongAccusedIds
            }
            val eliminated = candidates.take(2).map { it.id }.toSet()
            val message = if (eliminated.isNotEmpty()) {
                "عدسة التحقيق استبعدت ${eliminated.size} من الطلاب الأبرياء!"
            } else {
                "تم فحص معظم المشتبه بهم بالفعل!"
            }
            state.copy(
                hintUsed = true,
                clearedStudentIds = state.clearedStudentIds + eliminated,
                feedbackBanner = message,
            )
        }
    }

    fun accuseStudent(studentId: String) {
        val current = _gameplayState.value ?: return
        if (current.outcome != null) return
        val target = current.level.students.firstOrNull { it.id == studentId } ?: return

        if (target.isCulprit) {
            timerJob?.cancel()
            val stars = calculateStars(
                heartsRemaining = current.heartsRemaining,
                maxHearts = current.level.maxMistakes,
                timeLeft = current.timeLeftSeconds,
                totalTime = current.level.timeLimitSeconds,
                hintUsed = current.hintUsed,
            )
            val baseScore = 150 + current.level.levelNumber * 25
            val timeBonus = current.timeLeftSeconds * 5
            val heartBonus = current.heartsRemaining * 40
            val hintPenalty = if (current.hintUsed) 35 else 0
            val totalScore = (baseScore + timeBonus + heartBonus - hintPenalty).coerceAtLeast(100)

            _gameplayState.update {
                it?.copy(
                    selectedStudentId = null,
                    outcome = GameOutcome.WON,
                    earnedStars = stars,
                    earnedScore = totalScore,
                    isSavingResult = true,
                    saveErrorMessage = null,
                    feedbackBanner = null,
                )
            }

            viewModelScope.launch {
                val result = repository.recordLevelVictory(
                    userId = currentUserId,
                    displayName = displayName,
                    levelNumber = current.level.levelNumber,
                    stars = stars,
                    score = totalScore,
                    timeLeftSec = current.timeLeftSeconds,
                )
                _gameplayState.update { state ->
                    if (state == null) null
                    else if (result.isSuccess) {
                        state.copy(isSavingResult = false, saveErrorMessage = null)
                    } else {
                        state.copy(
                            isSavingResult = false,
                            saveErrorMessage = "تم حل المرحلة، لكن تعذر مزامنة النتيجة سحابياً.",
                        )
                    }
                }
            }
        } else {
            val newHearts = current.heartsRemaining - 1
            if (newHearts <= 0) {
                timerJob?.cancel()
                _gameplayState.update {
                    it?.copy(
                        selectedStudentId = null,
                        heartsRemaining = 0,
                        wrongAccusedIds = it.wrongAccusedIds + studentId,
                        outcome = GameOutcome.OUT_OF_HEARTS,
                        feedbackBanner = null,
                    )
                }
            } else {
                _gameplayState.update {
                    it?.copy(
                        selectedStudentId = null,
                        heartsRemaining = newHearts,
                        wrongAccusedIds = it.wrongAccusedIds + studentId,
                        feedbackBanner = "${target.name} بريء! خسرت محاولة تفتيش واحدة.",
                    )
                }
            }
        }
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                var shouldStop = false
                _gameplayState.update { state ->
                    if (state == null || state.outcome != null) {
                        shouldStop = true
                        state
                    } else if (state.timeLeftSeconds <= 1) {
                        shouldStop = true
                        state.copy(
                            timeLeftSeconds = 0,
                            selectedStudentId = null,
                            outcome = GameOutcome.TIME_UP,
                        )
                    } else {
                        state.copy(timeLeftSeconds = state.timeLeftSeconds - 1)
                    }
                }
                if (shouldStop) break
            }
        }
    }

    private fun calculateStars(
        heartsRemaining: Int,
        maxHearts: Int,
        timeLeft: Int,
        totalTime: Int,
        hintUsed: Boolean,
    ): Int {
        val ratio = if (totalTime > 0) timeLeft.toFloat() / totalTime else 0f
        return when {
            heartsRemaining == maxHearts && !hintUsed && ratio >= 0.30f -> 3
            heartsRemaining >= 1 && ratio >= 0.15f -> 2
            else -> 1
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val TAG = "ClassroomVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}

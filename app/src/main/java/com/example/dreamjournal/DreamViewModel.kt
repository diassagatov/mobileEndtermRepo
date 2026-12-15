package com.example.dreamjournal

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DreamViewModel(
    private val repository: DreamRepository,
    private val userPrefs: UserPreferences,
    private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(DreamUiState(userSession = userPrefs.getSession()))
    val uiState: StateFlow<DreamUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.allDreams.collect { list ->
                if (list.isEmpty()) {
                    seedInitialDreams()
                } else {
                    _uiState.update { state ->
                        val updatedSelected = state.selectedDream?.let { selected ->
                            list.find { it.id == selected.id }
                        }
                        state.copy(
                            dreams = list,
                            selectedDream = updatedSelected
                        )
                    }
                }
            }
        }
    }

    private suspend fun seedInitialDreams() {
        val initialDreams = listOf(
            DreamEntity(title = "Flying over Neon City", description = "I was soaring high above a sprawling futuristic city with neon lights reflecting off glass skyscrapers. Total freedom.", interpretation = "Desire for liberation and escaping daily routine stress.", status = "Lucid", createdAt = System.currentTimeMillis() - 86400000L * 1),
            DreamEntity(title = "Endless Ocean Waves", description = "Standing on a quiet shore while massive, gentle turquoise waves rolled in without making any sound.", interpretation = "Processing inner emotional calmness and peace.", status = "Analyzed", createdAt = System.currentTimeMillis() - 86400000L * 2),
            DreamEntity(title = "The Whispering Library", description = "Walking through infinite rows of ancient books where the books whispered secrets when touched.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 3),
            DreamEntity(title = "Climbing Glass Mountains", description = "Scaling a mountain made of translucent crystal glass under a starry purple sky.", interpretation = "Facing challenging goals with transparency and determination.", status = "Lucid", createdAt = System.currentTimeMillis() - 86400000L * 4),
            DreamEntity(title = "Lost in the Clockwork Maze", description = "Navigating shifting corridors made of giant ticking clock gears and golden pendulums.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 5),
            DreamEntity(title = "Meeting an Old Friend", description = "Drinking coffee in a sunlit Parisian cafe with a childhood friend I haven't seen in years.", interpretation = "Yearning for connection and nostalgic comfort.", status = "Analyzed", createdAt = System.currentTimeMillis() - 86400000L * 6),
            DreamEntity(title = "Breathing Underwater", description = "Swimming freely at the bottom of a coral reef, breathing comfortably as if I had gills.", interpretation = "Adapting successfully to overwhelming emotional depths.", status = "Lucid", createdAt = System.currentTimeMillis() - 86400000L * 7),
            DreamEntity(title = "The Golden Tiger", description = "A majestic golden tiger walked beside me through a misty bamboo forest, guiding the way.", interpretation = "Symbol of inner strength, courage, and intuition.", status = "Analyzed", createdAt = System.currentTimeMillis() - 86400000L * 8),
            DreamEntity(title = "Floating in Outer Space", description = "Drifting peacefully among colorful nebulas and distant galaxies without a space suit.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 9),
            DreamEntity(title = "Running on Clouds", description = "Running effortlessly across fluffy white clouds that felt like soft cotton candy.", interpretation = "Joyful optimism and lightness of spirit.", status = "Analyzed", createdAt = System.currentTimeMillis() - 86400000L * 10),
            DreamEntity(title = "The Secret Door", description = "Finding a hidden wooden door behind a bookshelf in my childhood home leading to a glowing garden.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 11),
            DreamEntity(title = "Chased by Shadows", description = "Running through a dark foggy alley away from abstract looming shadows.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 12),
            DreamEntity(title = "Solving the Ancient Riddle", description = "Standing before a giant stone sphinx and correctly answering a riddle about time and memory.", interpretation = "Intellectual breakthrough and problem-solving confidence.", status = "Lucid", createdAt = System.currentTimeMillis() - 86400000L * 13),
            DreamEntity(title = "Rain of Stardust", description = "Standing under an open sky while glowing silver stardust fell like gentle rain.", interpretation = "Awe, inspiration, and creative awakening.", status = "Analyzed", createdAt = System.currentTimeMillis() - 86400000L * 14),
            DreamEntity(title = "The Crystal Bridge", description = "Crossing a fragile glass bridge over a deep misty canyon with complete confidence.", interpretation = "Trusting oneself during precarious life transitions.", status = "Lucid", createdAt = System.currentTimeMillis() - 86400000L * 15),
            DreamEntity(title = "Conversations with Animals", description = "Sitting in a meadow having a meaningful conversation with a wise old owl.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 16),
            DreamEntity(title = "The Endless Staircase", description = "Walking up a spiral marble staircase that seemed to stretch infinitely into the clouds.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 17),
            DreamEntity(title = "Sunlight Through Stormclouds", description = "Standing in a dark stormy field when suddenly a brilliant beam of golden sunlight broke through.", interpretation = "Hope returning after a difficult period.", status = "Analyzed", createdAt = System.currentTimeMillis() - 86400000L * 18),
            DreamEntity(title = "Painting the Sky", description = "Holding a giant brush and painting vibrant auroras across the night sky.", interpretation = "Expressing creative control and manifesting desires.", status = "Lucid", createdAt = System.currentTimeMillis() - 86400000L * 19),
            DreamEntity(title = "The Midnight Train", description = "Boarding a vintage steam train with glowing windows heading toward an unknown destination.", interpretation = "", status = "Draft", createdAt = System.currentTimeMillis() - 86400000L * 20)
        )
        for (dream in initialDreams) {
            repository.insertDream(dream)
        }
    }

    fun selectDream(id: String) {
        viewModelScope.launch {
            repository.getDreamById(id).collect { dream ->
                _uiState.update { it.copy(selectedDream = dream) }
            }
        }
    }

    fun setupFormForCreate() {
        _uiState.update {
            it.copy(
                titleInput = "",
                descriptionInput = "",
                interpretationInput = "",
                statusInput = "Draft",
                titleError = null,
                descriptionError = null,
                isEditing = false,
                editingDreamId = null
            )
        }
    }

    fun setupFormForEdit(dream: DreamEntity) {
        _uiState.update {
            it.copy(
                titleInput = dream.title,
                descriptionInput = dream.description,
                interpretationInput = dream.interpretation,
                statusInput = dream.status,
                titleError = null,
                descriptionError = null,
                isEditing = true,
                editingDreamId = dream.id
            )
        }
    }

    fun onTitleChanged(value: String) {
        _uiState.update {
            it.copy(
                titleInput = value,
                titleError = if (value.trim().length >= 3) null else it.titleError
            )
        }
    }

    fun onDescriptionChanged(value: String) {
        _uiState.update {
            it.copy(
                descriptionInput = value,
                descriptionError = if (value.trim().length >= 10) null else it.descriptionError
            )
        }
    }

    fun onInterpretationChanged(value: String) {
        _uiState.update { it.copy(interpretationInput = value) }
    }

    fun onStatusChanged(value: String) {
        val currentInterpretation = _uiState.value.interpretationInput
        if (value == "Analyzed" && currentInterpretation.isBlank()) {
            _uiState.update {
                it.copy(
                    userMessage = "Interpretation cannot be empty when setting status to Analyzed."
                )
            }
            return
        }
        _uiState.update { it.copy(statusInput = value) }
    }

    fun saveDream(): Boolean {
        val state = _uiState.value
        val titleTrimmed = state.titleInput.trim()
        val descriptionTrimmed = state.descriptionInput.trim()
        val interpretationTrimmed = state.interpretationInput.trim()

        var hasError = false
        var tError: String? = null
        var dError: String? = null

        if (titleTrimmed.length < 3) {
            tError = "Title must be at least 3 characters"
            hasError = true
        }

        if (descriptionTrimmed.length < 10) {
            dError = "Description must be at least 10 characters"
            hasError = true
        }

        if (state.statusInput == "Analyzed" && interpretationTrimmed.isBlank()) {
            _uiState.update {
                it.copy(
                    userMessage = "Interpretation is required for Analyzed status.",
                    titleError = tError,
                    descriptionError = dError
                )
            }
            return false
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    titleError = tError,
                    descriptionError = dError
                )
            }
            return false
        }

        viewModelScope.launch {
            if (state.isEditing && state.editingDreamId != null) {
                val existing = state.dreams.find { it.id == state.editingDreamId }
                val updatedDream = DreamEntity(
                    id = state.editingDreamId,
                    title = titleTrimmed,
                    description = descriptionTrimmed,
                    interpretation = interpretationTrimmed,
                    status = state.statusInput,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
                repository.updateDream(updatedDream)
                _uiState.update { it.copy(selectedDream = updatedDream, userMessage = "Dream updated successfully") }
            } else {
                val newDream = DreamEntity(
                    title = titleTrimmed,
                    description = descriptionTrimmed,
                    interpretation = interpretationTrimmed,
                    status = state.statusInput
                )
                repository.insertDream(newDream)
                _uiState.update { it.copy(userMessage = "Dream saved successfully") }
            }
        }

        return true
    }

    fun updateDreamStatus(dream: DreamEntity, newStatus: String) {
        if (newStatus == "Analyzed" && dream.interpretation.isBlank()) {
            _uiState.update {
                it.copy(userMessage = "Interpretation cannot be empty for Analyzed status. Add an interpretation first!")
            }
            return
        }

        viewModelScope.launch {
            val updated = dream.copy(status = newStatus)
            repository.updateDream(updated)
            _uiState.update {
                it.copy(
                    selectedDream = updated,
                    userMessage = "Status updated to $newStatus"
                )
            }
        }
    }

    fun analyzeDreamWithAI(dream: DreamEntity) {
        val session = _uiState.value.userSession
        if (session.isAnonymous) {
            _uiState.update {
                it.copy(userMessage = "🔒 Please sign in to use AI Dream Analysis.")
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, userMessage = "🤖 Contacting OpenAI GPT-4o-mini...") }
        viewModelScope.launch {
            val prompt = "Analyze this dream and provide a concise psychological interpretation. Title: ${dream.title}. Description: ${dream.description}"
            val aiResult = getGPTAnswer(prompt)

            if (aiResult.startsWith("⚠️") || aiResult.contains("error", ignoreCase = true) || aiResult.contains("Code:") || aiResult.contains("429")) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "❌ AI Error: $aiResult"
                    )
                }
                return@launch
            }

            val updated = dream.copy(
                interpretation = if (dream.interpretation.isBlank()) aiResult else "${dream.interpretation}\n\n🤖 AI: $aiResult",
                status = "Analyzed",
                isSynced = false
            )
            repository.updateDream(updated)
            NotificationHelper.showNotification(
                context,
                "AI Analysis Complete",
                "Your dream \"${dream.title}\" was successfully analyzed by OpenAI!"
            )
            _uiState.update {
                it.copy(
                    selectedDream = updated,
                    isLoading = false,
                    userMessage = "✨ Dream successfully analyzed by OpenAI!"
                )
            }
        }
    }

    fun deleteDream(dream: DreamEntity, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteDream(dream)
            _uiState.update {
                it.copy(
                    lastDeletedDream = dream,
                    selectedDream = null,
                    userMessage = "Dream deleted"
                )
            }
            onSuccess()
        }
    }

    fun undoDelete() {
        val deleted = _uiState.value.lastDeletedDream ?: return
        viewModelScope.launch {
            repository.insertDream(deleted)
            _uiState.update {
                it.copy(
                    lastDeletedDream = null,
                    userMessage = "Dream restored"
                )
            }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }

    // Auth & Role Methods
    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(emailInput = value, authError = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(passwordInput = value, authError = null) }
    }

    fun signIn(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.emailInput.isBlank() || state.passwordInput.length < 6) {
            _uiState.update { it.copy(authError = "Enter valid email and password (min 6 chars)") }
            return
        }
        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            kotlinx.coroutines.delay(600) // Simulate network auth delay
            val session = UserSession(
                uid = "user_${state.emailInput.hashCode()}",
                email = state.emailInput.trim(),
                displayName = state.emailInput.substringBefore("@").replaceFirstChar { it.uppercase() },
                isAnonymous = false
            )
            userPrefs.saveSession(session)
            _uiState.update {
                it.copy(
                    userSession = session,
                    isLoading = false,
                    userMessage = "Signed in successfully as ${session.displayName}!"
                )
            }
            onSuccess()
        }
    }

    fun signUp(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.emailInput.isBlank() || state.passwordInput.length < 6) {
            _uiState.update { it.copy(authError = "Enter valid email and password (min 6 chars)") }
            return
        }
        _uiState.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            kotlinx.coroutines.delay(600) // Simulate network registration delay
            val session = UserSession(
                uid = "user_${state.emailInput.hashCode()}",
                email = state.emailInput.trim(),
                displayName = state.emailInput.substringBefore("@").replaceFirstChar { it.uppercase() },
                isAnonymous = false
            )
            userPrefs.saveSession(session)
            _uiState.update {
                it.copy(
                    userSession = session,
                    isLoading = false,
                    userMessage = "Account created & signed in as ${session.displayName}!"
                )
            }
            onSuccess()
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        userPrefs.clearSession()
        _uiState.update {
            it.copy(
                userSession = UserSession(), // revert to guest session
                emailInput = "",
                passwordInput = "",
                userMessage = "Signed out. Currently browsing as Guest."
            )
        }
        onSuccess()
    }

    fun continueAsGuest(onSuccess: () -> Unit) {
        userPrefs.clearSession()
        _uiState.update {
            it.copy(
                userSession = UserSession(),
                userMessage = "Browsing as Guest User."
            )
        }
        onSuccess()
    }
}

class DreamViewModelFactory(
    private val repository: DreamRepository,
    private val userPrefs: UserPreferences,
    private val context: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DreamViewModel::class.java)) {
            return DreamViewModel(repository, userPrefs, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalUserSettings
import com.example.data.local.PreferencesManager
import com.example.data.model.AppSettings
import com.example.data.model.Category
import com.example.data.model.DefaultSeedData
import com.example.data.model.FavoriteItem
import com.example.data.model.Institution
import com.example.data.model.MergedNotification
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationState
import com.example.data.model.PopupSettings
import com.example.data.model.UiState
import com.example.data.remote.FreeStudyRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FreeStudyViewModel(
    private val repository: FreeStudyRepository,
    private val preferencesManager: PreferencesManager,
    private val currentUserId: String
) : ViewModel() {

    private companion object {
        const val TAG = "FreeStudyVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow("all")
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val localSettings: StateFlow<LocalUserSettings> = preferencesManager.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = LocalUserSettings()
        )

    private fun <T> Flow<T>.toSafeUiState(
        tagName: String,
        fallbackOnEmpty: ((T) -> T)? = null
    ): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { value ->
            val resolved = fallbackOnEmpty?.invoke(value) ?: value
            UiState.Success(resolved)
        }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $tagName", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $tagName"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val institutionsState: StateFlow<UiState<List<Institution>>> = repository.observeInstitutions()
        .toSafeUiState("institutions") { list ->
            list.ifEmpty { DefaultSeedData.defaultInstitutions }
        }

    val categoriesState: StateFlow<UiState<List<Category>>> = repository.observeCategories()
        .toSafeUiState("categories") { list ->
            list.ifEmpty { DefaultSeedData.defaultCategories }
        }

    val favoritesState: StateFlow<UiState<List<FavoriteItem>>> = repository.observeFavorites(currentUserId)
        .toSafeUiState("favorites")

    val appSettings: StateFlow<AppSettings> = repository.observeAppSettings()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Using default app settings", firestoreError ?: error)
            emit(DefaultSeedData.defaultAppSettings)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DefaultSeedData.defaultAppSettings
        )

    val whatsappPopup: StateFlow<PopupSettings> = repository.observePopupSettings(
        "whatsapp",
        DefaultSeedData.defaultWhatsAppPopup
    )
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(DefaultSeedData.defaultWhatsAppPopup)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DefaultSeedData.defaultWhatsAppPopup
        )

    val telegramPopup: StateFlow<PopupSettings> = repository.observePopupSettings(
        "telegram",
        DefaultSeedData.defaultTelegramPopup
    )
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(DefaultSeedData.defaultTelegramPopup)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DefaultSeedData.defaultTelegramPopup
        )

    val mergedNotificationsState: StateFlow<UiState<List<MergedNotification>>> = combine(
        repository.observeNotifications(),
        repository.observeNotificationStates(currentUserId)
    ) { items, states ->
        val effectiveItems = items.ifEmpty { DefaultSeedData.defaultNotifications }
        val stateMap = states.associateBy { it.notificationId }
        effectiveItems.mapNotNull { item ->
            val st = stateMap[item.id]
            if (st?.dismissed == true) {
                null
            } else {
                MergedNotification(
                    item = item,
                    read = st?.read ?: false,
                    dismissed = false
                )
            }
        }
    }
        .toSafeUiState("notifications")

    val unreadNotificationCount: StateFlow<Int> = mergedNotificationsState
        .map { state ->
            when (state) {
                is UiState.Success -> state.data.count { !it.read }
                else -> 0
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = 0
        )

    init {
        viewModelScope.launch {
            Firebase.auth.currentUser?.let { user ->
                repository.ensureUserProfile(user)
            }
        }
        viewModelScope.launch {
            repository.observeUserProfile(currentUserId)
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                }
                .collect { profile ->
                    if (profile != null) {
                        preferencesManager.setAppearanceMode(profile.appearanceMode)
                        preferencesManager.setSoundEnabled(profile.soundEnabled)
                        preferencesManager.setNotificationsEnabled(profile.notificationsEnabled)
                        preferencesManager.setLanguage(profile.language)
                    }
                }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun submitSearch(query: String) {
        val cleaned = query.trim()
        if (cleaned.isNotEmpty()) {
            viewModelScope.launch {
                preferencesManager.addSearchQuery(cleaned)
            }
        }
    }

    fun removeSearchHistoryItem(query: String) {
        viewModelScope.launch {
            preferencesManager.removeSearchQuery(query)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            preferencesManager.clearSearchHistory()
        }
    }

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun toggleFavorite(institution: Institution, currentlyFavorite: Boolean) {
        viewModelScope.launch {
            val result = repository.toggleFavorite(currentUserId, institution, currentlyFavorite)
            if (result.isSuccess) {
                _snackbarMessage.value = if (currentlyFavorite) {
                    "Removed ${institution.name} from Favorites"
                } else {
                    "Added ${institution.name} to Favorites"
                }
            } else {
                _snackbarMessage.value = "Could not update favorite. Please try again."
            }
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.setNotificationState(currentUserId, notificationId, read = true, dismissed = false)
        }
    }

    fun markAllNotificationsRead(notifications: List<MergedNotification>) {
        viewModelScope.launch {
            val ids = notifications.filter { !it.read }.map { it.item.id }
            if (ids.isNotEmpty()) {
                repository.markAllNotificationsRead(currentUserId, ids)
                _snackbarMessage.value = "All notifications marked as read"
            }
        }
    }

    fun dismissNotification(notificationId: String) {
        viewModelScope.launch {
            repository.setNotificationState(currentUserId, notificationId, read = true, dismissed = true)
            _snackbarMessage.value = "Notification removed"
        }
    }

    fun updateAppearanceMode(mode: String) {
        viewModelScope.launch {
            preferencesManager.setAppearanceMode(mode)
            repository.updateUserPreferences(currentUserId, appearanceMode = mode)
        }
    }

    fun updateSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setSoundEnabled(enabled)
            repository.updateUserPreferences(currentUserId, soundEnabled = enabled)
        }
    }

    fun updateNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setNotificationsEnabled(enabled)
            repository.updateUserPreferences(currentUserId, notificationsEnabled = enabled)
        }
    }

    fun updateLanguage(language: String) {
        viewModelScope.launch {
            preferencesManager.setLanguage(language)
            repository.updateUserPreferences(currentUserId, language = language)
        }
    }

    fun dismissWhatsAppPopup() {
        viewModelScope.launch {
            preferencesManager.setWhatsAppPopupDismissed(true)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }
}

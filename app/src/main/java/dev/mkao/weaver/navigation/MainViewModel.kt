package dev.mkao.weaver.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mkao.weaver.data.preferences.UserPreferencesRepository
import dev.mkao.weaver.util.AppConstants
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

class MainViewModel(
    preferencesRepository: UserPreferencesRepository,
) : ViewModel() {
    val isOnboardingCompleted = preferencesRepository.isOnboardingCompleted
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(AppConstants.STATE_FLOW_TIMEOUT_MS),
            initialValue = null,
        )
}

package dev.mkao.weaver.features.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.mkao.weaver.data.preferences.UserPreferencesRepository
import dev.mkao.weaver.domain.analytics.AnalyticsEvent
import dev.mkao.weaver.domain.analytics.AnalyticsHelper
import dev.mkao.weaver.features.shared.LanguageConstants
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val analyticsHelper: AnalyticsHelper,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state = _state.asStateFlow()

    init {
        val (language, country) = deviceDefaultEdition()
        _state.value = OnboardingState(
            selectedCountryCode = country,
            selectedLanguageCode = language,
        )
        analyticsHelper.logEvent(AnalyticsEvent.OnboardingStarted)
    }

    /**
     * Suggests a news edition from the device locale: the device language picks
     * the edition, and the device region picks the country when that edition
     * serves it. Falls back to en/US for unsupported languages.
     */
    private fun deviceDefaultEdition(): Pair<String, String> {
        val locale = Locale.getDefault()
        val edition = LanguageConstants.languages.firstOrNull { it.code == locale.language }
            ?: return FALLBACK_LANGUAGE to FALLBACK_COUNTRY
        val country = edition.abbreviations.firstOrNull { it.equals(locale.country, ignoreCase = true) }
            ?: edition.abbreviations.first()
        return edition.code to country
    }

    fun onStepCompleted(step: Int) {
        analyticsHelper.logEvent(AnalyticsEvent.OnboardingStepCompleted(step))
    }

    fun onSkip() {
        analyticsHelper.logEvent(AnalyticsEvent.OnboardingSkipped)
        finishOnboarding()
    }

    fun onCountrySelected(countryCode: String, languageCode: String) {
        _state.update { it.copy(selectedCountryCode = countryCode, selectedLanguageCode = languageCode) }
    }

    fun toggleTopic(topic: String) {
        _state.update {
            val topics = it.selectedTopics.toMutableSet()
            if (topics.contains(topic)) {
                topics.remove(topic)
            } else {
                topics.add(topic)
            }
            it.copy(selectedTopics = topics)
        }
    }

    fun onLayoutSelected(layout: String) {
        _state.update { it.copy(selectedLayout = layout) }
    }

    fun finishOnboarding() {
        viewModelScope.launch {
            preferencesRepository.setEdition(
                _state.value.selectedLanguageCode,
                _state.value.selectedCountryCode.lowercase(),
            )
            preferencesRepository.setPreferredTopics(_state.value.selectedTopics)
            preferencesRepository.setPreferredLayout(_state.value.selectedLayout)
            preferencesRepository.setOnboardingCompleted(true)
            analyticsHelper.logEvent(
                AnalyticsEvent.OnboardingFinished(
                    country = _state.value.selectedCountryCode,
                    topics = _state.value.selectedTopics,
                    layout = _state.value.selectedLayout,
                ),
            )
            _state.update { it.copy(isFinished = true) }
        }
    }
}

data class OnboardingState(
    val selectedCountryCode: String = FALLBACK_COUNTRY,
    val selectedLanguageCode: String = FALLBACK_LANGUAGE,
    val selectedTopics: Set<String> = emptySet(),
    val selectedLayout: String = "default",
    val isFinished: Boolean = false,
)

private const val FALLBACK_LANGUAGE = "en"
private const val FALLBACK_COUNTRY = "US"

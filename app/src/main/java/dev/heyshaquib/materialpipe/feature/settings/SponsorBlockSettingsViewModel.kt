package dev.heyshaquib.materialpipe.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.heyshaquib.materialpipe.core.datastore.PreferencesRepository
import dev.heyshaquib.materialpipe.core.datastore.SponsorBlockAction
import dev.heyshaquib.materialpipe.core.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SponsorBlockSettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())

    fun toggleEnabled() {
        viewModelScope.launch { preferencesRepository.setSponsorBlockEnabled(!preferences.value.sponsorBlockEnabled) }
    }

    fun setSponsor(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategorySponsor(action) }
    fun setIntro(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategoryIntro(action) }
    fun setOutro(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategoryOutro(action) }
    fun setInteraction(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategoryInteraction(action) }
    fun setSelfPromo(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategorySelfPromo(action) }
    fun setMusicOfftopic(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategoryMusicOfftopic(action) }
    fun setPreview(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategoryPreview(action) }
    fun setFiller(action: SponsorBlockAction) = viewModelScope.launch { preferencesRepository.setSbCategoryFiller(action) }
    fun toggleSkipToast() = viewModelScope.launch { preferencesRepository.setSbShowSkipToast(!preferences.value.sbShowSkipToast) }
    fun toggleSegmentMarkers() = viewModelScope.launch { preferencesRepository.setSbShowSegmentMarkers(!preferences.value.sbShowSegmentMarkers) }
}

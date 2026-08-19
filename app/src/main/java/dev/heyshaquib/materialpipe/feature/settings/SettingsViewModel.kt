package dev.heyshaquib.materialpipe.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.heyshaquib.materialpipe.core.datastore.PreferencesRepository
import dev.heyshaquib.materialpipe.core.datastore.ThemeMode
import dev.heyshaquib.materialpipe.core.datastore.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import android.content.Context
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.userPreferences
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserPreferences())


    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun toggleDynamicColor() {
        viewModelScope.launch {
            preferencesRepository.setDynamicColor(!preferences.value.dynamicColorEnabled)
        }
    }

    fun setDefaultResolution(resolution: String) {
        viewModelScope.launch {
            preferencesRepository.setDefaultResolution(resolution)
        }
    }

    fun setMaxCacheSizeMb(sizeMb: Int) {
        viewModelScope.launch {
            preferencesRepository.setMaxCacheSizeMb(sizeMb)
        }
    }

    fun toggleAutoplay() {
        viewModelScope.launch {
            preferencesRepository.setAutoplay(!preferences.value.autoplayEnabled)
        }
    }

    fun toggleCaptions() {
        viewModelScope.launch {
            preferencesRepository.setCaptions(!preferences.value.captionsEnabled)
        }
    }

    fun toggleSponsorBlock() {
        viewModelScope.launch {
            preferencesRepository.setSponsorBlockEnabled(!preferences.value.sponsorBlockEnabled)
        }
    }

    fun toggleRyd() {
        viewModelScope.launch {
            preferencesRepository.setReturnYouTubeDislikeEnabled(!preferences.value.returnYouTubeDislikeEnabled)
        }
    }

    fun toggleDeArrowTitles() {
        viewModelScope.launch {
            preferencesRepository.setDeArrowTitlesEnabled(!preferences.value.deArrowTitlesEnabled)
        }
    }

    fun toggleDeArrowThumbnails() {
        viewModelScope.launch {
            preferencesRepository.setDeArrowThumbnailsEnabled(!preferences.value.deArrowThumbnailsEnabled)
        }
    }

    fun setContentLanguage(language: String) {
        viewModelScope.launch {
            preferencesRepository.setContentLanguage(language)
        }
    }

    fun setContentCountry(country: String) {
        viewModelScope.launch {
            preferencesRepository.setContentCountry(country)
        }
    }


    fun toggleWatchHistory() {
        viewModelScope.launch {
            preferencesRepository.setWatchHistoryEnabled(!preferences.value.watchHistoryEnabled)
        }
    }

    fun toggleSearchHistory() {
        viewModelScope.launch {
            preferencesRepository.setSearchHistoryEnabled(!preferences.value.searchHistoryEnabled)
        }
    }

    fun setExternalDownloader(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.setExternalDownloader(packageName)
        }
    }

    fun setCustomExternalDownloaderPackage(packageName: String) {
        viewModelScope.launch {
            preferencesRepository.setCustomExternalDownloaderPackage(packageName)
        }
    }

    fun setCustomExternalDownloaderTitle(title: String) {
        viewModelScope.launch {
            preferencesRepository.setCustomExternalDownloaderTitle(title)
        }
    }

    fun toggleDownloaderEnabled(packageName: String) {
        viewModelScope.launch {
            val currentDisabled = preferences.value.disabledDownloaders
            val newDisabled = if (currentDisabled.contains(packageName)) {
                currentDisabled - packageName
            } else {
                currentDisabled + packageName
            }
            preferencesRepository.setDisabledDownloaders(newDisabled)
        }
    }

    fun addCustomDownloader(packageName: String, title: String) {
        viewModelScope.launch {
            val currentCustom = preferences.value.customDownloaders
            val entry = "$packageName|$title"
            val filtered = currentCustom.filterNot { it.startsWith("$packageName|") }.toSet()
            preferencesRepository.setCustomDownloaders(filtered + entry)
        }
    }

    fun removeCustomDownloader(packageName: String) {
        viewModelScope.launch {
            val currentCustom = preferences.value.customDownloaders
            val filtered = currentCustom.filterNot { it.startsWith("$packageName|") }.toSet()
            preferencesRepository.setCustomDownloaders(filtered)
            
            // If the deleted downloader was currently selected, reset to default
            if (preferences.value.externalDownloaderPackage == packageName) {
                preferencesRepository.setExternalDownloader("")
            }
        }
    }
}

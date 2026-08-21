package com.abhii.instaarchive.ui

import android.app.Application
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.abhii.instaarchive.InstaArchiveApp
import com.abhii.instaarchive.data.repository.BackupRepository
import com.abhii.instaarchive.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = getApplication<InstaArchiveApp>()
    val repository = BackupRepository(app, app.database.uploadedFileDao())
    val preferencesRepository = app.userPreferencesRepository

    val settings: StateFlow<AppSettings> = preferencesRepository.appSettingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppSettings()
        )

    val uploadedFiles: StateFlow<List<UploadedFileRecord>> = repository.uploadedFiles
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun importFile(uri: Uri, fileName: String, fileType: FileType) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val record = repository.importFile(uri, fileName, fileType)
                Toast.makeText(app, "Imported ${record.name}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(app, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun importRawContent(content: String, fileName: String, fileType: FileType) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val record = repository.importRawContent(content, fileName, fileType)
                Toast.makeText(app, "Auto-saved ${record.name}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(app, "Auto-save failed: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteFile(id: String) {
        viewModelScope.launch {
            repository.deleteFile(id)
            Toast.makeText(app, "File removed", Toast.LENGTH_SHORT).show()
        }
    }

    fun clearAllFiles() {
        viewModelScope.launch {
            repository.clearAllFiles()
            Toast.makeText(app, "All files cleared", Toast.LENGTH_SHORT).show()
        }
    }

    fun updateTheme(themeMode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.updateTheme(themeMode)
        }
    }

    fun updateHapticFeedback(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateHapticFeedback(enabled)
        }
    }

    fun updateAnimations(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAnimationsEnabled(enabled)
        }
    }

    fun updateAnimationSpeed(speed: AnimationSpeed) {
        viewModelScope.launch {
            preferencesRepository.updateAnimationSpeed(speed)
        }
    }

    fun updateCompactMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateCompactMode(enabled)
        }
    }

    fun updateAutoSave(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAutoSave(enabled)
        }
    }

    fun updateConfirmBeforeDelete(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateConfirmBeforeDelete(enabled)
        }
    }

    fun updateAutomaticBackup(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAutomaticBackup(enabled)
        }
    }

    fun updateAutoBackupBeforeChanges(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateAutoBackupBeforeChanges(enabled)
        }
    }

    fun updateMaxBackupHistory(max: Int) {
        viewModelScope.launch {
            preferencesRepository.updateMaxBackupHistory(max)
        }
    }
}

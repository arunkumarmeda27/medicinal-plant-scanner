package com.example.myapplication.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.MedicinalPlantEntity
import com.example.myapplication.repository.PlantRepository
import com.example.myapplication.scanner.PlantIdentificationResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface ScanUiState {
    object Idle : ScanUiState
    object Scanning : ScanUiState
    data class Success(
        val result: PlantIdentificationResult,
        val isSaved: Boolean = false
    ) : ScanUiState
    data class Error(val message: String) : ScanUiState
}

class PlantViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PlantRepository(application)

    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanUiState: StateFlow<ScanUiState> = _scanUiState.asStateFlow()

    private val _savedPlants = MutableStateFlow<List<MedicinalPlantEntity>>(emptyList())
    val savedPlants: StateFlow<List<MedicinalPlantEntity>> = _savedPlants.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPlant = MutableStateFlow<MedicinalPlantEntity?>(null)
    val selectedPlant: StateFlow<MedicinalPlantEntity?> = _selectedPlant.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    init {
        loadSavedPlants()
    }

    private fun loadSavedPlants() {
        viewModelScope.launch {
            repository.allPlants.collectLatest { list ->
                _savedPlants.value = list
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            repository.searchPlants(query).collectLatest { list ->
                _savedPlants.value = list
            }
        }
    }

    fun scanPlantImage(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            _scanUiState.value = ScanUiState.Scanning
            try {
                val result = repository.identifyPlant(uri)
                _scanUiState.value = ScanUiState.Success(result)
            } catch (e: Exception) {
                _scanUiState.value = ScanUiState.Error("Failed to scan plant: ${e.localizedMessage}")
            }
        }
    }

    fun scanPlantBitmap(bitmap: Bitmap) {
        viewModelScope.launch(Dispatchers.IO) {
            _scanUiState.value = ScanUiState.Scanning
            try {
                val result = repository.identifyPlant(bitmap)
                _scanUiState.value = ScanUiState.Success(result)
            } catch (e: Exception) {
                _scanUiState.value = ScanUiState.Error("Failed to identify plant bitmap: ${e.localizedMessage}")
            }
        }
    }

    fun saveScannedPlantToDatabase(result: PlantIdentificationResult, customDescription: String? = null) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.savePlantToDatabase(result, customDescription)
                val currentState = _scanUiState.value
                if (currentState is ScanUiState.Success) {
                    _scanUiState.value = currentState.copy(isSaved = true)
                }
                _userMessage.value = "Saved '${result.plantName}' description into Database!"
            } catch (e: Exception) {
                _userMessage.value = "Error saving plant: ${e.localizedMessage}"
            }
        }
    }

    fun saveCatalogPlantToDatabase(plant: MedicinalPlantEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.insertCustomPlant(plant)
                _userMessage.value = "'${plant.name}' description saved to Database!"
            } catch (e: Exception) {
                _userMessage.value = "Error saving catalog plant: ${e.localizedMessage}"
            }
        }
    }

    fun updatePlantInDatabase(plant: MedicinalPlantEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.updatePlant(plant)
                _userMessage.value = "Updated description for '${plant.name}' in Database."
            } catch (e: Exception) {
                _userMessage.value = "Error updating plant: ${e.localizedMessage}"
            }
        }
    }

    fun deletePlantFromDatabase(plant: MedicinalPlantEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deletePlant(plant)
                if (_selectedPlant.value?.id == plant.id) {
                    _selectedPlant.value = null
                }
                _userMessage.value = "Deleted '${plant.name}' from Database."
            } catch (e: Exception) {
                _userMessage.value = "Error deleting plant: ${e.localizedMessage}"
            }
        }
    }

    fun toggleFavorite(plantId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleFavorite(plantId)
        }
    }

    fun selectPlant(plant: MedicinalPlantEntity?) {
        _selectedPlant.value = plant
    }

    fun resetScanner() {
        _scanUiState.value = ScanUiState.Idle
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun getKnowledgeCatalog(): List<MedicinalPlantEntity> {
        return repository.getKnowledgeCatalog()
    }
}

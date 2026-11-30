package com.example.myapplication.repository

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import com.example.myapplication.data.MedicinalPlantDao
import com.example.myapplication.data.MedicinalPlantEntity
import com.example.myapplication.data.PlantDatabase
import com.example.myapplication.scanner.PlantIdentificationEngine
import com.example.myapplication.scanner.PlantIdentificationResult
import kotlinx.coroutines.flow.Flow

class PlantRepository(private val context: Context) {

    private val db = PlantDatabase.getDatabase(context)
    private val plantDao: MedicinalPlantDao = db.medicinalPlantDao()
    private val identificationEngine = PlantIdentificationEngine(context)

    val allPlants: Flow<List<MedicinalPlantEntity>> = plantDao.getAllPlants()

    fun searchPlants(query: String): Flow<List<MedicinalPlantEntity>> {
        return if (query.isBlank()) {
            allPlants
        } else {
            plantDao.searchPlants(query.trim())
        }
    }

    suspend fun savePlantToDatabase(result: PlantIdentificationResult, customDescription: String? = null): Long {
        val entity = MedicinalPlantEntity(
            name = result.plantName,
            scientificName = result.scientificName,
            category = result.category,
            description = customDescription ?: result.description,
            medicinalUses = result.medicinalUses,
            dosageAndPreparation = result.dosageAndPreparation,
            warningsAndSideEffects = result.warningsAndSideEffects,
            imageUri = result.imageUri,
            confidenceScore = result.confidenceScore
        )
        return plantDao.insertPlant(entity)
    }

    suspend fun insertCustomPlant(plant: MedicinalPlantEntity): Long {
        return plantDao.insertPlant(plant)
    }

    suspend fun updatePlant(plant: MedicinalPlantEntity) {
        plantDao.updatePlant(plant)
    }

    suspend fun deletePlant(plant: MedicinalPlantEntity) {
        plantDao.deletePlant(plant)
    }

    suspend fun toggleFavorite(id: Int) {
        plantDao.toggleFavorite(id)
    }

    fun identifyPlant(uri: Uri): PlantIdentificationResult {
        return identificationEngine.identifyPlantFromUri(uri)
    }

    fun identifyPlant(bitmap: Bitmap): PlantIdentificationResult {
        return identificationEngine.identifyPlantFromBitmap(bitmap)
    }

    fun getKnowledgeCatalog(): List<MedicinalPlantEntity> {
        return identificationEngine.getCatalog()
    }
}

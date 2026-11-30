package com.example.myapplication.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicinal_plants")
data class MedicinalPlantEntity(
    @field:PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val scientificName: String,
    val category: String,
    val description: String,
    val medicinalUses: String,
    val dosageAndPreparation: String,
    val warningsAndSideEffects: String,
    val imageUri: String? = null,
    val scannedDate: Long = System.currentTimeMillis(),
    val confidenceScore: Float = 0.95f,
    val isFavorite: Boolean = false
)

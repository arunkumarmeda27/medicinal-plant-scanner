package com.example.myapplication.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicinalPlantDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlant(plant: MedicinalPlantEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlants(plants: List<MedicinalPlantEntity>)

    @Update
    suspend fun updatePlant(plant: MedicinalPlantEntity)

    @Delete
    suspend fun deletePlant(plant: MedicinalPlantEntity)

    @Query("SELECT * FROM medicinal_plants ORDER BY scannedDate DESC")
    fun getAllPlants(): Flow<List<MedicinalPlantEntity>>

    @Query("SELECT * FROM medicinal_plants WHERE id = :id")
    fun getPlantById(id: Int): Flow<MedicinalPlantEntity?>

    @Query("SELECT * FROM medicinal_plants WHERE name LIKE '%' || :query || '%' OR scientificName LIKE '%' || :query || '%' OR medicinalUses LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%' ORDER BY scannedDate DESC")
    fun searchPlants(query: String): Flow<List<MedicinalPlantEntity>>

    @Query("SELECT COUNT(*) FROM medicinal_plants")
    suspend fun getPlantCount(): Int

    @Query("UPDATE medicinal_plants SET isFavorite = CASE WHEN isFavorite = 1 THEN 0 ELSE 1 END WHERE id = :id")
    suspend fun toggleFavorite(id: Int): Int
}

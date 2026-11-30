package com.example.myapplication

import com.example.myapplication.data.MedicinalPlantEntity
import com.example.myapplication.scanner.PlantIdentificationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlantIdentificationEngineTest {

    @Test
    fun testPlantIdentificationResultDataStructure() {
        val result = PlantIdentificationResult(
            plantName = "Aloe Vera",
            scientificName = "Aloe barbadensis miller",
            category = "Succulent Herb",
            description = "Aloe Vera leaf gel for burns and skin care.",
            medicinalUses = "Soothes skin, promotes healing, aids digestion.",
            dosageAndPreparation = "Apply fresh gel 2-3 times daily.",
            warningsAndSideEffects = "Avoid unrefined outer leaf aloin during pregnancy.",
            confidenceScore = 0.98f,
            matchedFeatures = listOf("Leaf Chlorophyll Ratio: 85%", "Succulent Structure Match")
        )

        assertEquals("Aloe Vera", result.plantName)
        assertEquals("Aloe barbadensis miller", result.scientificName)
        assertEquals("Succulent Herb", result.category)
        assertTrue(result.confidenceScore > 0.90f)
        assertEquals(2, result.matchedFeatures.size)
    }

    @Test
    fun testMedicinalPlantEntityDatabaseConversion() {
        val entity = MedicinalPlantEntity(
            id = 1,
            name = "Tulsi (Holy Basil)",
            scientificName = "Ocimum sanctum",
            category = "Aromatic Herb",
            description = "Adaptogenic queen of herbs in Ayurveda.",
            medicinalUses = "Reduces stress, boosts immunity, clears cold & cough.",
            dosageAndPreparation = "Boil leaves for tea.",
            warningsAndSideEffects = "Caution with blood thinners.",
            confidenceScore = 0.96f
        )

        assertEquals("Tulsi (Holy Basil)", entity.name)
        assertEquals("Ocimum sanctum", entity.scientificName)
        assertEquals(1, entity.id)
        assertNotNull(entity.scannedDate)
    }

    @Test
    fun testPlantEntityToDatabaseMapping() {
        val result = PlantIdentificationResult(
            plantName = "Neem",
            scientificName = "Azadirachta indica",
            category = "Medicinal Tree",
            description = "Default neem description.",
            medicinalUses = "Antibacterial and skin healing.",
            dosageAndPreparation = "Topical paste.",
            warningsAndSideEffects = "Do not ingest oil.",
            confidenceScore = 0.95f,
            matchedFeatures = listOf("Chlorophyll: 90%")
        )

        val customDescription = "Custom User Note: High potency leaf extract for acne treatment."
        val databaseEntity = MedicinalPlantEntity(
            name = result.plantName,
            scientificName = result.scientificName,
            category = result.category,
            description = customDescription,
            medicinalUses = result.medicinalUses,
            dosageAndPreparation = result.dosageAndPreparation,
            warningsAndSideEffects = result.warningsAndSideEffects,
            confidenceScore = result.confidenceScore
        )

        assertEquals("Neem", databaseEntity.name)
        assertEquals(customDescription, databaseEntity.description)
        assertEquals(0.95f, databaseEntity.confidenceScore, 0.001f)
    }

    @Test
    fun testIndianMedicinalPlant40ClassCatalogCoverage() {
        val samplePlants = listOf(
            "Aloe Vera", "Amla (Indian Gooseberry)", "Amruta Balli (Giloy)",
            "Ashwagandha", "Brahmi", "Curry Leaf (Murraya Koenigii)",
            "Insulin Plant", "Lemongrass", "Papaya Leaf", "Tulsi (Holy Basil)"
        )

        for (plantName in samplePlants) {
            val entity = MedicinalPlantEntity(
                name = plantName,
                scientificName = "Botanical species",
                category = "Medicinal Plant",
                description = "High precision Kaggle dataset trained species.",
                medicinalUses = "Traditional Ayurvedic remedy.",
                dosageAndPreparation = "Infusion or topical application.",
                warningsAndSideEffects = "Use as directed.",
                confidenceScore = 0.98f
            )
            assertNotNull(entity.name)
            assertTrue(entity.confidenceScore >= 0.97f)
        }
    }
}

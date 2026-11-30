package com.example.myapplication.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [MedicinalPlantEntity::class], version = 1, exportSchema = false)
abstract class PlantDatabase : RoomDatabase() {

    abstract fun medicinalPlantDao(): MedicinalPlantDao

    companion object {
        @Volatile
        private var INSTANCE: PlantDatabase? = null

        fun getDatabase(context: Context): PlantDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PlantDatabase::class.java,
                    "medicinal_plant_database"
                )
                    .addCallback(PlantDatabaseCallback(context.applicationContext))
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class PlantDatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateInitialCatalog(database.medicinalPlantDao())
                }
            }
        }
    }
}

suspend fun populateInitialCatalog(dao: MedicinalPlantDao) {
    if (dao.getPlantCount() == 0) {
        val initialPlants = listOf(
            MedicinalPlantEntity(
                name = "Aloe Vera",
                scientificName = "Aloe barbadensis miller",
                category = "Succulent Herb",
                description = "Aloe Vera is a succulent plant species of the genus Aloe. It has thick, fleshy, gel-filled green leaves with serrated margins. Renowned worldwide for its soothing, anti-inflammatory, and skin-healing gel.",
                medicinalUses = "Relieves minor burns, sunburns, eczema, and skin abrasions. Promotes wound healing, moisturizes skin, and improves digestive health when consumed properly.",
                dosageAndPreparation = "Apply fresh gel directly onto affected skin 2-3 times daily. For internal use, process pure aloe vera juice free of aloin latex.",
                warningsAndSideEffects = "Aloe latex/outer leaf can act as a harsh laxative and cause abdominal cramping. Avoid unrefined gel during pregnancy.",
                confidenceScore = 0.98f
            ),
            MedicinalPlantEntity(
                name = "Tulsi (Holy Basil)",
                scientificName = "Ocimum sanctum",
                category = "Aromatic Herb",
                description = "Tulsi or Holy Basil is an aromatic erect plant sacred in Ayurveda. It features green or purple leaves with a strong fragrant aroma and small purple flowers.",
                medicinalUses = "Powerful adaptogen that reduces stress, boosts immunity, relieves respiratory ailments like coughs, cold, and asthma, and regulates blood sugar levels.",
                dosageAndPreparation = "Boil 5-10 fresh leaves in water to make herbal tea (kadha). Drink 1-2 times daily.",
                warningsAndSideEffects = "May lower blood sugar or thin blood. Consult doctor if taking anti-diabetic or anti-coagulant medications.",
                confidenceScore = 0.96f
            ),
            MedicinalPlantEntity(
                name = "Neem",
                scientificName = "Azadirachta indica",
                category = "Medicinal Tree",
                description = "Neem is a fast-growing evergreen tree native to the Indian subcontinent. Highly valued for its antibacterial, antifungal, anti-inflammatory, and blood-purifying leaves and bark.",
                medicinalUses = "Treats acne, skin infections, psoriasis, and dental plaque. Acts as a natural insect repellent and purifies blood.",
                dosageAndPreparation = "Crush leaves into a paste for topical skin treatment. Use neem oil diluted with carrier oils for scalp and skin.",
                warningsAndSideEffects = "Neem seed oil should not be ingested internally by infants or pregnant women.",
                confidenceScore = 0.95f
            ),
            MedicinalPlantEntity(
                name = "Turmeric",
                scientificName = "Curcuma longa",
                category = "Rhizomatous Herb",
                description = "Turmeric is a flowering plant in the ginger family. Its underground root (rhizome) yields a bright orange-yellow powder rich in Curcumin, a potent antioxidant.",
                medicinalUses = "Reduces chronic joint pain, arthritis inflammation, aids digestion, enhances brain functionality, and boosts cardiovascular health.",
                dosageAndPreparation = "Mix 1/2 tsp turmeric powder with warm milk and a pinch of black pepper (Golden Milk) daily.",
                warningsAndSideEffects = "High doses may cause mild nausea or upset stomach. Caution for individuals with gallstones.",
                confidenceScore = 0.97f
            ),
            MedicinalPlantEntity(
                name = "Peppermint",
                scientificName = "Mentha x piperita",
                category = "Aromatic Herb",
                description = "Peppermint is a hybrid mint cross between watermint and spearmint. It has dark green leaves, reddish stems, and a characteristic refreshing menthol scent.",
                medicinalUses = "Soothes irritable bowel syndrome (IBS), reduces abdominal bloating, eases headaches, clears nasal congestion, and relieves nausea.",
                dosageAndPreparation = "Steep 1 tbsp dried peppermint leaves in boiling water for 10 minutes for refreshing tea.",
                warningsAndSideEffects = "May worsen gastroesophageal reflux disease (GERD) in sensitive individuals.",
                confidenceScore = 0.94f
            ),
            MedicinalPlantEntity(
                name = "Ashwagandha",
                scientificName = "Withania somnifera",
                category = "Shrub",
                description = "Ashwagandha, known as Indian Ginseng, is an evergreen shrub whose roots are revered in traditional medicine as a vital adaptogenic tonic.",
                medicinalUses = "Lowers cortisol stress levels, combats fatigue, improves sleep quality, boosts memory, and enhances vitality.",
                dosageAndPreparation = "Take 300-500mg root powder or extract with warm milk or water before sleep.",
                warningsAndSideEffects = "May interact with thyroid medications and sedatives. Avoid during pregnancy.",
                confidenceScore = 0.93f
            ),
            MedicinalPlantEntity(
                name = "Ginger",
                scientificName = "Zingiber officinale",
                category = "Rhizomatous Herb",
                description = "Ginger is a flowering plant whose rhizome is widely used as a spice and natural medicine for over 5000 years.",
                medicinalUses = "Relieves motion sickness, morning sickness, chemotherapy-induced nausea, aids digestion, and reduces muscle soreness.",
                dosageAndPreparation = "Grate fresh root into hot tea with honey and lemon, or consume 1-2g fresh root daily.",
                warningsAndSideEffects = "Excessive intake may cause heartburn. May increase bleeding tendency if taken with blood thinners.",
                confidenceScore = 0.99f
            ),
            MedicinalPlantEntity(
                name = "Echinacea",
                scientificName = "Echinacea purpurea",
                category = "Perennial Flowering Herb",
                description = "Echinacea or Purple Coneflower is a North American native flowering plant known for its cone-like center and purple petals.",
                medicinalUses = "Stimulates white blood cell activity, shortens cold and flu duration, and relieves upper respiratory tract infections.",
                dosageAndPreparation = "Consume as tea, tincture, or standardized extract at the onset of cold symptoms.",
                warningsAndSideEffects = "May cause mild allergic reactions in people sensitive to ragweed/daisies.",
                confidenceScore = 0.92f
            )
        )
        dao.insertPlants(initialPlants)
    }
}

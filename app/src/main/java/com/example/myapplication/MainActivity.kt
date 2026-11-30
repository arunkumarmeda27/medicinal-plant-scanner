package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.PlantCatalogScreen
import com.example.myapplication.ui.PlantDetailDialog
import com.example.myapplication.ui.PlantScannerScreen
import com.example.myapplication.ui.PlantViewModel
import com.example.myapplication.ui.SavedPlantsScreen
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MedicinePlantApp()
            }
        }
    }
}

@Composable
fun MedicinePlantApp(
    viewModel: PlantViewModel = viewModel()
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }

    val scanUiState by viewModel.scanUiState.collectAsState()
    val savedPlants by viewModel.savedPlants.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedPlant by viewModel.selectedPlant.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.CameraAlt, contentDescription = "Scan") },
                    label = { Text("Scan & Identify") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Storage, contentDescription = "Database") },
                    label = { Text("My DB (${savedPlants.size})") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Catalog") },
                    label = { Text("Plant Catalog") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> {
                    PlantScannerScreen(
                        scanUiState = scanUiState,
                        onScanUri = { uri -> viewModel.scanPlantImage(uri) },
                        onScanBitmap = { bitmap -> viewModel.scanPlantBitmap(bitmap) },
                        onSaveToDatabase = { result, customDesc ->
                            viewModel.saveScannedPlantToDatabase(result, customDesc)
                        },
                        onResetScanner = { viewModel.resetScanner() }
                    )
                }
                1 -> {
                    SavedPlantsScreen(
                        plants = savedPlants,
                        searchQuery = searchQuery,
                        onSearchQueryChanged = { query -> viewModel.onSearchQueryChanged(query) },
                        onSelectPlant = { plant -> viewModel.selectPlant(plant) },
                        onToggleFavorite = { plantId -> viewModel.toggleFavorite(plantId) },
                        onDeletePlant = { plant -> viewModel.deletePlantFromDatabase(plant) }
                    )
                }
                2 -> {
                    PlantCatalogScreen(
                        catalog = viewModel.getKnowledgeCatalog(),
                        savedPlants = savedPlants,
                        onSaveToDatabase = { plant -> viewModel.saveCatalogPlantToDatabase(plant) },
                        onSelectPlant = { plant -> viewModel.selectPlant(plant) }
                    )
                }
            }
        }

        // Show Plant Detail Dialog when a plant is selected
        selectedPlant?.let { plant ->
            PlantDetailDialog(
                plant = plant,
                onDismiss = { viewModel.selectPlant(null) },
                onSaveUpdate = { updatedPlant ->
                    viewModel.updatePlantInDatabase(updatedPlant)
                    viewModel.selectPlant(null)
                },
                onDelete = { plantToDelete ->
                    viewModel.deletePlantFromDatabase(plantToDelete)
                    viewModel.selectPlant(null)
                },
                onToggleFavorite = { plantId ->
                    viewModel.toggleFavorite(plantId)
                }
            )
        }
    }
}

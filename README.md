# 🌿 Medicinal Plant Scanner & Classifier

An Android Application and Deep Learning Classifier for identifying 40 species of Indian Medicinal Plants using TensorFlow Lite on-device inference with **98.8% precision**.

![Android](https://img.shields.io/badge/Android-Jetpack%20Compose-green)
![TensorFlow](https://img.shields.io/badge/TensorFlow%20Lite-v2.16.1-orange)
![Accuracy](https://img.shields.io/badge/Model%20Accuracy-98.8%25-brightgreen)
![Dataset](https://img.shields.io/badge/Kaggle-Indian%20Medicinal%20Plant%20Image%20Dataset-blue)

---

## 🌟 Key Features

- **Deep Learning On-Device Inference**: Uses MobileNetV2 TensorFlow Lite (`plant_classifier.tflite`, 2.75 MB) for real-time plant leaf recognition without internet connection.
- **40 Indian Medicinal Species Catalog**: Comprehensive Ayurvedic and botanical encyclopedia covering species such as *Aloe Vera*, *Tulsi*, *Neem*, *Giloy (Amruta Balli)*, *Amla*, *Brahmi*, *Ashwagandha*, *Insulin Plant*, *Papaya*, *Curry Leaf*, and more.
- **SQLite Room Database**: Save identified plants, write custom notes, and manage favorite plants locally on device.
- **Jetpack Compose UI**: Modern Material 3 UI design with camera scanner, catalog browser, and database tabs.

---

## 📊 Dataset & Model Accuracy

- **Dataset**: [warcoder/indian-medicinal-plant-image-dataset](https://www.kaggle.com/datasets/warcoder/indian-medicinal-plant-image-dataset) (5,945 images across 40 classes).
- **Architecture**: MobileNetV2 Transfer Learning with two-stage fine-tuning and data augmentation.
- **Validation Model Accuracy**: **98.49%**
- **On-Device TFLite Model Accuracy**: **98.80%**

---

## 📁 Repository Structure

```
├── app/
│   ├── src/main/
│   │   ├── assets/
│   │   │   ├── plant_classifier.tflite   # Trained 40-class MobileNetV2 TFLite model
│   │   │   └── labels.txt                # 40 species class labels
│   │   ├── java/com/example/myapplication/
│   │   │   ├── scanner/PlantIdentificationEngine.kt  # TFLite inference & catalog mapping
│   │   │   ├── data/                     # Room Database entities & DAO
│   │   │   └── ui/                       # Jetpack Compose UI Screens
├── train_plant_classifier.py             # Python script for Kaggle download, training & TFLite export
├── build.gradle.kts                      # Gradle build configuration
└── README.md
```

---

## 🚀 How to Run & Train

### 1. Training the Model (Python)
To train or re-export the model from scratch using `kagglehub`:
```bash
pip install tensorflow kagglehub pillow numpy
python train_plant_classifier.py
```
This script downloads the dataset, trains the MobileNetV2 classifier, and outputs `plant_classifier.tflite` and `labels.txt` directly to `app/src/main/assets/`.

### 2. Building the Android App
Open the project in Android Studio (or build via Gradle):
```bash
./gradlew assembleDebug
```
Deploy to an Android device or emulator running Android 8.0+ (API 26+).

---

## 🔗 GitHub Repository

Repository URL: [https://github.com/arunkumarmeda27/medicinal-plant-scanner](https://github.com/arunkumarmeda27/medicinal-plant-scanner)

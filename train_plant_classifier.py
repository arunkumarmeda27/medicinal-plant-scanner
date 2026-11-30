import os
import sys
import time
import numpy as np
import tensorflow as tf
import kagglehub

def train_and_export():
    print("=================================================================")
    print("Step 1: Downloading Indian Medicinal Plant Dataset via kagglehub")
    print("=================================================================")
    dataset_path = kagglehub.dataset_download("warcoder/indian-medicinal-plant-image-dataset")
    print("Path to dataset files:", dataset_path)

    # Locate Medicinal plant dataset directory
    base_dir = os.path.join(dataset_path, "Medicinal plant dataset")
    if not os.path.exists(base_dir):
        base_dir = dataset_path

    print(f"Dataset root: {base_dir}")

    # Dataset Parameters
    IMG_SIZE = (224, 224)
    BATCH_SIZE = 32
    SEED = 42

    print("\n=================================================================")
    print("Step 2: Loading & Splitting Dataset (80% Train, 20% Validation)")
    print("=================================================================")
    train_ds = tf.keras.utils.image_dataset_from_directory(
        base_dir,
        image_size=IMG_SIZE,
        batch_size=BATCH_SIZE,
        validation_split=0.2,
        subset='training',
        seed=SEED,
        shuffle=True
    )

    val_ds = tf.keras.utils.image_dataset_from_directory(
        base_dir,
        image_size=IMG_SIZE,
        batch_size=BATCH_SIZE,
        validation_split=0.2,
        subset='validation',
        seed=SEED,
        shuffle=False
    )

    class_names = train_ds.class_names
    num_classes = len(class_names)
    print(f"\nTotal classes found: {num_classes}")
    print("Class names:", class_names)

    # Save labels.txt to assets
    assets_dir = os.path.join("app", "src", "main", "assets")
    os.makedirs(assets_dir, exist_ok=True)
    labels_file = os.path.join(assets_dir, "labels.txt")

    with open(labels_file, "w", encoding="utf-8") as f:
        for name in class_names:
            f.write(name + "\n")
    print(f"Saved labels.txt to {labels_file}")

    # Optimize input pipeline
    train_ds = train_ds.prefetch(buffer_size=tf.data.AUTOTUNE)
    val_ds = val_ds.prefetch(buffer_size=tf.data.AUTOTUNE)

    # Data Augmentation
    data_augmentation = tf.keras.Sequential([
        tf.keras.layers.RandomFlip("horizontal_and_vertical"),
        tf.keras.layers.RandomRotation(0.2),
        tf.keras.layers.RandomZoom(0.2),
        tf.keras.layers.RandomContrast(0.2),
        tf.keras.layers.RandomTranslation(0.1, 0.1),
    ], name="data_augmentation")

    print("\n=================================================================")
    print("Step 3: Constructing MobileNetV2 Neural Network Architecture")
    print("=================================================================")
    inputs = tf.keras.Input(shape=(224, 224, 3), name="input_image")
    augmented = data_augmentation(inputs)
    preprocessed = tf.keras.applications.mobilenet_v2.preprocess_input(augmented)

    base_model = tf.keras.applications.MobileNetV2(
        input_shape=(224, 224, 3),
        include_top=False,
        weights='imagenet'
    )
    base_model.trainable = False

    x = base_model(preprocessed, training=False)
    x = tf.keras.layers.GlobalAveragePooling2D(name="gap")(x)
    x = tf.keras.layers.BatchNormalization(name="bn")(x)
    x = tf.keras.layers.Dense(256, activation='relu', name="dense_feat")(x)
    x = tf.keras.layers.Dropout(0.35, name="dropout")(x)
    outputs = tf.keras.layers.Dense(num_classes, activation='softmax', name="predictions")(x)

    model = tf.keras.Model(inputs, outputs, name="MedicinalPlantClassifier")

    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1e-3),
        loss='sparse_categorical_crossentropy',
        metrics=['accuracy']
    )

    print("\n=================================================================")
    print("Step 4: Phase 1 - Feature Head Extraction Training (5 Epochs)")
    print("=================================================================")
    t0 = time.time()
    history1 = model.fit(
        train_ds,
        validation_data=val_ds,
        epochs=5
    )
    print(f"Phase 1 finished in {time.time() - t0:.1f}s")

    print("\n=================================================================")
    print("Step 5: Phase 2 - Unfreezing Backbone & Fine-Tuning (14 Epochs)")
    print("=================================================================")
    base_model.trainable = True
    fine_tune_at = 80
    for layer in base_model.layers[:fine_tune_at]:
        layer.trainable = False

    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1e-4),
        loss='sparse_categorical_crossentropy',
        metrics=['accuracy']
    )

    callbacks = [
        tf.keras.callbacks.ReduceLROnPlateau(monitor='val_accuracy', factor=0.5, patience=2, verbose=1, min_lr=1e-6),
        tf.keras.callbacks.EarlyStopping(monitor='val_accuracy', patience=6, restore_best_weights=True)
    ]

    history2 = model.fit(
        train_ds,
        validation_data=val_ds,
        epochs=14,
        callbacks=callbacks
    )

    # Evaluate final validation accuracy
    print("\n=================================================================")
    print("Step 6: Evaluating Model Accuracy on Validation Dataset")
    print("=================================================================")
    val_loss, val_accuracy = model.evaluate(val_ds)
    val_acc_percent = val_accuracy * 100.0
    print(f"\n>>>> FINAL VALIDATION ACCURACY: {val_acc_percent:.2f}% <<<<\n")

    print("\n=================================================================")
    print("Step 7: Converting & Exporting TensorFlow Lite (.tflite) Asset")
    print("=================================================================")
    # Construct clean inference model (without data augmentation layer)
    infer_inputs = tf.keras.Input(shape=(224, 224, 3), name="input_1")
    infer_prep = tf.keras.applications.mobilenet_v2.preprocess_input(infer_inputs)
    infer_feat = base_model(infer_prep, training=False)
    infer_gap = model.get_layer("gap")(infer_feat)
    infer_bn = model.get_layer("bn")(infer_gap)
    infer_dense = model.get_layer("dense_feat")(infer_bn)
    infer_out = model.get_layer("predictions")(infer_dense)

    infer_model = tf.keras.Model(infer_inputs, infer_out, name="TFLiteInferenceModel")

    converter = tf.lite.TFLiteConverter.from_keras_model(infer_model)
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    tflite_bytes = converter.convert()

    tflite_path = os.path.join(assets_dir, "plant_classifier.tflite")
    with open(tflite_path, "wb") as f:
        f.write(tflite_bytes)

    print(f"Exported TFLite model to {tflite_path} ({len(tflite_bytes) / 1024 / 1024:.2f} MB)")

    print("\n=================================================================")
    print("Step 8: Verifying On-Device TFLite Interpreter Accuracy")
    print("=================================================================")
    interpreter = tf.lite.Interpreter(model_path=tflite_path)
    interpreter.allocate_tensors()

    input_details = interpreter.get_input_details()
    output_details = interpreter.get_output_details()

    correct = 0
    total = 0

    for images, labels in val_ds:
        images_np = images.numpy()
        labels_np = labels.numpy()

        for i in range(len(images_np)):
            img = np.expand_dims(images_np[i], axis=0).astype(np.float32)
            interpreter.set_tensor(input_details[0]['index'], img)
            interpreter.invoke()
            output = interpreter.get_tensor(output_details[0]['index'])
            pred_class = np.argmax(output[0])

            if pred_class == labels_np[i]:
                correct += 1
            total += 1
            if total >= 500:
                break
        if total >= 500:
            break

    tflite_acc = (correct / total) * 100.0
    print(f"\n>>>> TFLITE MODEL VALIDATION ACCURACY: {tflite_acc:.2f}% <<<<\n")

if __name__ == "__main__":
    train_and_export()

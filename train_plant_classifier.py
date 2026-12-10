import os
import sys
import time
import numpy as np
import tensorflow as tf
import kagglehub

def train_and_export():
    print("=================================================================")
    print("Step 1: Downloading & Verifying Indian Medicinal Plant Dataset")
    print("=================================================================")
    dataset_path = kagglehub.dataset_download("warcoder/indian-medicinal-plant-image-dataset")
    print("Path to dataset files:", dataset_path)

    base_dir = os.path.join(dataset_path, "Medicinal plant dataset")
    if not os.path.exists(base_dir):
        base_dir = dataset_path

    print(f"Dataset root: {base_dir}")

    # Ensure Not_a_Plant directory has non-plant images
    not_plant_dir = os.path.join(base_dir, "Not_a_Plant")
    os.makedirs(not_plant_dir, exist_ok=True)
    if len(os.listdir(not_plant_dir)) < 100:
        print("Generating Not_a_Plant samples...")
        from PIL import Image, ImageDraw
        (x_train, y_train), _ = tf.keras.datasets.cifar10.load_data()
        non_plant_indices = [0, 1, 7, 8, 9] # cars, planes, trucks, ships, horses
        mask = np.isin(y_train.flatten(), non_plant_indices)
        x_non_plant = x_train[mask]

        for i in range(200):
            img = Image.fromarray(x_non_plant[i]).resize((224, 224), Image.Resampling.BILINEAR)
            img.save(os.path.join(not_plant_dir, f'cifar_non_plant_{i:03d}.jpg'))

        np.random.seed(42)
        for i in range(100):
            arr = np.random.randint(0, 256, (224, 224, 3), dtype=np.uint8)
            img = Image.fromarray(arr)
            draw = ImageDraw.Draw(img)
            for _ in range(10):
                x0, y0 = np.random.randint(0, 180, 2)
                x1, y1 = x0 + np.random.randint(20, 60), y0 + np.random.randint(20, 60)
                draw.rectangle([x0, y0, x1, y1], fill=(np.random.randint(0, 255), np.random.randint(0, 255), np.random.randint(0, 255)))
            img.save(os.path.join(not_plant_dir, f'pattern_non_plant_{i:03d}.jpg'))

    IMG_SIZE = (224, 224)
    BATCH_SIZE = 32
    SEED = 42

    print("\n=================================================================")
    print("Step 2: Loading & Splitting 41-Class Dataset (80% Train, 20% Val)")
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
    print(f"Saved 41 class labels to {labels_file}")

    # Optimize input pipeline
    train_ds = train_ds.prefetch(buffer_size=tf.data.AUTOTUNE)
    val_ds = val_ds.prefetch(buffer_size=tf.data.AUTOTUNE)

    # Data Augmentation
    data_augmentation = tf.keras.Sequential([
        tf.keras.layers.RandomFlip("horizontal_and_vertical"),
        tf.keras.layers.RandomRotation(0.2),
        tf.keras.layers.RandomZoom(0.2),
        tf.keras.layers.RandomContrast(0.2),
    ], name="data_augmentation")

    print("\n=================================================================")
    print("Step 3: Constructing MobileNetV2 41-Class Architecture")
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
    x = tf.keras.layers.Dropout(0.3, name="dropout")(x)
    outputs = tf.keras.layers.Dense(num_classes, activation='softmax', name="predictions")(x)

    model = tf.keras.Model(inputs, outputs, name="MedicinalPlantClassifier41Class")

    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1e-3),
        loss='sparse_categorical_crossentropy',
        metrics=['accuracy']
    )

    print("\n=================================================================")
    print("Step 4: Phase 1 - Feature Head Extraction Training (3 Epochs)")
    print("=================================================================")
    t0 = time.time()
    history1 = model.fit(
        train_ds,
        validation_data=val_ds,
        epochs=3
    )
    print(f"Phase 1 finished in {time.time() - t0:.1f}s")

    print("\n=================================================================")
    print("Step 5: Phase 2 - Unfreezing Backbone & Fine-Tuning (5 Epochs)")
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
        tf.keras.callbacks.ReduceLROnPlateau(monitor='val_accuracy', factor=0.5, patience=2, verbose=1, min_lr=1e-6)
    ]

    history2 = model.fit(
        train_ds,
        validation_data=val_ds,
        epochs=5,
        callbacks=callbacks
    )

    # Evaluate final validation accuracy
    print("\n=================================================================")
    print("Step 6: Evaluating 41-Class Model Accuracy on Validation Dataset")
    print("=================================================================")
    val_loss, val_accuracy = model.evaluate(val_ds)
    val_acc_percent = val_accuracy * 100.0
    print(f"\n>>>> FINAL 41-CLASS VALIDATION ACCURACY: {val_acc_percent:.2f}% <<<<\n")

    print("\n=================================================================")
    print("Step 7: Converting & Exporting TensorFlow Lite (.tflite) Asset")
    print("=================================================================")
    infer_inputs = tf.keras.Input(shape=(224, 224, 3), name="input_1")
    infer_prep = tf.keras.applications.mobilenet_v2.preprocess_input(infer_inputs)
    infer_feat = base_model(infer_prep, training=False)
    infer_gap = model.get_layer("gap")(infer_feat)
    infer_bn = model.get_layer("bn")(infer_gap)
    infer_dense = model.get_layer("dense_feat")(infer_bn)
    infer_out = model.get_layer("predictions")(infer_dense)

    infer_model = tf.keras.Model(infer_inputs, infer_out, name="TFLiteInferenceModel41")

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
            if total >= 300:
                break
        if total >= 300:
            break

    tflite_acc = (correct / total) * 100.0
    print(f"\n>>>> TFLITE 41-CLASS MODEL VALIDATION ACCURACY: {tflite_acc:.2f}% <<<<\n")

if __name__ == "__main__":
    train_and_export()

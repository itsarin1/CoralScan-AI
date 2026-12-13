# Android deployment — V4

Canonical runtime assets: [`app/src/main/assets`](../../app/src/main/assets). The model binary is already tracked there; do not duplicate it under `ml/`.

- `coralscan_model.tflite`: 12,192,500 bytes, FP16 weights
- `labels.txt`: Dead, Bleached, Healthy, Non-Coral
- `model_config.json`: preprocessing and calibrated rejection policy

SHA256: `0130496a3dffac22432a64564d8122cbad0ecdbf2805e4ba8ed8b24da2313313`

Kotlin inference: `app/src/main/java/com/coralscan/ai/ml/CoralClassifier.kt`. Real predictions replace dummy results. Build command on Windows: `./gradlew.bat :app:assembleDebug`. APK: `app/build/outputs/apk/debug/app-debug.apk`.

Use RGB 224×224 float32 values 0–255; do not divide by 255 externally. Apply temperature scaling to log probabilities, then reject if max calibrated probability is below 0.42. Device-level preprocessing parity and runtime QA must still be tested. No field deployment approval.

# CoralScan AI

**Offline-first coral bleaching image classification for Android.**

> Status: In development. Model performance and mobile compatibility are not yet verified.

## Overview
CoralScan AI is a student computer vision project that aims to classify underwater coral photographs as healthy or bleached using on-device machine learning. It is an educational prototype, not a diagnostic or ecological survey instrument.

## Planned features
- Capture a photo or select one from the gallery.
- Preview and analyze a coral image offline using a TensorFlow Lite model.
- Display the predicted class and model score.
- Store and delete scan history locally.
- Explain model limitations and dataset provenance.

## Architecture
```mermaid
flowchart LR
  A[Google Drive dataset] --> B[Colab training and evaluation]
  B --> C[TFLite export and parity test]
  C --> D[Android assets]
  E[Camera or gallery] --> F[Image preprocessing]
  F --> G[LiteRT inference]
  D --> G
  G --> H[Result screen]
  H --> I[Room local history]
```

Android uses Kotlin, Jetpack Compose, ViewModels, repositories, CameraX, Android Photo Picker, LiteRT and Room. No remote backend is required for inference.

## Project resources
- [Training notebook](https://colab.research.google.com/drive/1Cr6epLYPpsw7JhSFbHxUOACf8pQ74uXd?usp=sharing)
- [Dataset folder](https://drive.google.com/drive/folders/1EQ0cj1MfzOjW5dlRzYQT4XjljSqwFY4E?usp=sharing)
- [Design resources](design/README.md)
- [Architecture](docs/architecture.md)
- [Model contract](docs/model-specification.md)
- [Testing checklist](docs/testing.md)
- [Team workflow](CONTRIBUTING.md)

Access to the linked notebook and dataset depends on their sharing settings. Dataset identity, license, label order and actual model metrics must be confirmed by the team.

## Repository layout
```text
android/           # Android Studio project (to be added)
machine-learning/  # Training/export notebooks and evaluation
design/            # Figma link and design specifications
docs/              # Architecture, dataset, model and test documentation
.github/           # Issue and pull request templates
```

## Getting started
1. Clone this repository and switch to `develop` once the maintainer creates it.
2. Install Android Studio and the SDK specified by the Android project.
3. Open `android/` after the initial Android project is committed; sync Gradle.
4. Obtain the validated model and label files from the ML contributor and place them in `android/app/src/main/assets/`.
5. Run on an emulator or physical Android device. Use a physical device for camera tests.

## Team
| Role | Member | Responsibility |
|---|---|---|
| ML engineer | TBD | Training, evaluation, export |
| UI/UX developer | TBD | Figma, design system, home/about |
| Camera developer | TBD | Camera, gallery, preview, preprocessing |
| ML integration developer | TBD | Inference, ViewModel, result |
| Integration and QA lead | TBD | Navigation, history, review, release |

## Evaluation and limitations
Report held-out test accuracy, per-class precision/recall/F1, macro F1, confusion matrix, and conversion parity. Do not publish estimated or fabricated metrics. A two-class classifier can misclassify non-coral images; a low score alone does not reliably reject them. Validate external images and any rejection policy before claiming generalization. Predictions describe visual appearance, not biological causes.

## Privacy
Photos and history are intended to remain on the device. Do not commit personal images, credentials, signing keys or restricted datasets.

## License
License pending team approval. Dataset and third-party assets retain their original licensing terms.

<!-- CORALSCAN_FINAL_ML_START -->

## Final Machine Learning Model

CoralScan AI uses EfficientNetV2B0 V4, a Convolutional Neural
Network (CNN), for offline coral condition classification
on Android.

### Classification Classes

- Dead
- Bleached
- Healthy
- Non-Coral

Low-confidence predictions are rejected as Uncertain.

### Model Specifications

| Specification | Value |
|---|---|
| Architecture | EfficientNetV2B0 V4 |
| Model format | TensorFlow Lite |
| Quantization | FP16 weights |
| Input resolution | 224 x 224 RGB |
| Input data type | Float32 |
| Input pixel range | 0-255 |
| Model size | 11.63 MiB |
| Temperature | 0.9830675192762601 |
| Confidence threshold | 0.42 |
| Inference | On-device using LiteRT |

### Evaluation Results

| Metric | Result |
|---|---:|
| Final dataset | 18,292 images |
| Training | 13,219 images |
| Validation | 1,627 images |
| Calibration | 911 images |
| Reference test | 2,535 images |
| Validation accuracy | 85.00% |
| Reference test accuracy | 87.34% |
| Reference test Macro F1 | 84.65% |
| External diagnostic accuracy | 76.06% |
| Coralscapes external accuracy | 57.67% |
| Keras-TFLite prediction agreement | 100% (140 images) |

The application is an academic prototype. External
generalization remains limited. Successful Android
compilation does not establish field reliability.

### Machine Learning Documentation

- [ML Development Guide](ml/README.md)
- [Dataset Documentation](ml/DATASET.md)
- [Final Model Card](ml/MODEL_CARD.md)
- [Experiment History](ml/EXPERIMENT_HISTORY.md)
- [Research Notebooks](ml/notebooks/)
- [Final Evaluation](ml/evaluation/final/)
- [Android Deployment](ml/deployment/README.md)
- [Research References](ml/references/README.md)

### Research Sources

- [Original Dataset](https://bit.ly/ThreeFoldsGemastik)
- [Algorithm References](https://drive.google.com/drive/folders/1j3ec0-z-qezyefkjJN1KHCSA3nniGbpv?usp=sharing)

<!-- CORALSCAN_FINAL_ML_END -->

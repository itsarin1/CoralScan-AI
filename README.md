# CoralScan AI 🌊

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

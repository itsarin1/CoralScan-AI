# CoralScan AI — Machine learning

CoralScan classifies a single RGB image into Dead, Bleached, Healthy or Non-Coral. V3 uses a fine-tuned ResNet50 and an FP16 TFLite export for offline Android inference. This is a deployment candidate, not a validated field diagnostic tool.

## Notebooks

| Notebook | Purpose | Environment |
|---|---|---|
| `archive/V1_Initial_Experiment.ipynb` | Three-class CNN baseline | Colab |
| `archive/V2_ResNet50_4Classes.ipynb` | Four-class baseline and mobile export | Colab |
| `notebooks/00_V3_Dataset_Audit.ipynb` | Audit, cleaning and underwater hard-negative collection | Colab |
| `notebooks/01_V3_Data_Preparation.ipynb` | Human review and transfer archive | Colab CPU |
| `notebooks/02_V3_Model_Development.ipynb` | Grouped split, screening, training and benchmark | Kaggle GPU |
| `notebooks/03_V3_Evaluation_Deployment.ipynb` | FP16 export, threshold selection and testing | Kaggle |

Run V3 in numerical order. Notebook 01 depends on the saved audit and review files from Notebook 00. The review requires human decisions before export; do not run all cells blindly. Attach the transfer dataset in Notebook 02, and attach both that dataset and the saved Notebook 02 outputs in Notebook 03. Historical notebooks are records of exploratory runs and may contain failed attempts or session-dependent steps.

## Validation benchmark

| Model (fine-tuned) | Accuracy | Macro F1 |
|---|---:|---:|
| ResNet50 | 86.16% | 82.40% |
| EfficientNetV2B0 | 85.03% | 80.98% |
| MobileNetV3Large | 85.19% | 80.77% |

ResNet50 was selected by validation macro F1. See [Model card](MODEL_CARD.md) and [Dataset notes](DATASET.md).

## Artifacts

Keep original datasets, full review manifests, `.keras` checkpoints and transfer/training ZIP archives in the team's restricted storage. Copy the original aggregate evaluation CSV/JSON files into `evaluation/` and the original `labels.txt` and `model_config.json` into `deployment/` before publishing. The latter includes the actual model SHA-256; do not recreate it by guessing. The TFLite binary belongs in the Android integration branch once its distribution rights and packaging are checked.

## Reproducibility notes

These are edited copies of the supplied notebooks with original recorded numeric results, not fresh executions. Public copies omit raw photo previews and interactive display payloads where applicable. Notebook 01 retains an earlier failed export; the later successful transfer is corroborated by Notebook 02. Notebook 03 had an extra `D` after a loop header, removed in this copy. Runtime dependencies, external datasets and checkpoints are not bundled. No end-to-end rerun was performed after editing. Check course attribution requirements before submission.

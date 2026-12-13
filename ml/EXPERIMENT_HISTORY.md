# Experiment history

| Experiment | Outcome |
|---|---|
| V1 / V2 | Early baseline and ResNet50 four-class exploration; historical archive |
| V3 | ResNet50, EfficientNetV2B0 and MobileNetV3Large compared; external weaknesses motivated V4 |
| V4 | Improved dataset and CNN fine-tuning; selected EfficientNetV2B0 |
| V4.1 | Ensemble exploration; not selected |
| V4.2 | Coralscapes data addition; not selected |
| V5 / V5.1 | Swin Transformer exploration; excluded by CNN-only requirement |
| V4.3 | Focal loss and selective fine-tuning; validation macro F1 79.95% |
| V6 | Shared hierarchical EfficientNet CNN; validation macro F1 79.94% |
| Final | V4 original: validation macro F1 80.73%, all six validation guardrails; V4.3 and V6 each passed four |

V4 was selected according to validation guardrails and calibration constraints, not because it passed every external quality target. Final diagnostic results: V4 and V6 raw accuracy 76.06%, V4.3 73.40%. V6 had slightly better frozen diagnostic macro F1 than V4, but failed the validation guardrails. See final experiment reports. No further training is required for the agreed prototype scope; further research is needed for field reliability.

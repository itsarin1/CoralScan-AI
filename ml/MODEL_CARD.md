# Model card — CoralScan AI V3

**Status:** Android deployment candidate.

## Model and inference contract

- Fine-tuned ResNet50, ImageNet initialization, FP16 weight export (44.88 MiB).
- Input: `[1, 224, 224, 3]`, RGB float32, pixels 0–255, bilinear resize. Model preprocessing is embedded. Do not divide by 255 or apply ResNet preprocessing a second time.
- Output: `[1, 4]`, float32 softmax. Class order: Dead, Bleached, Healthy, Non-Coral.
- Accept the argmax class if its score is at least 0.73; otherwise return Uncertain. Uncertain is a rejection decision, not a fifth trained class.

## Internal evaluation

| Metric | Result |
|---|---:|
| Test images | 2,535 |
| Raw accuracy | 87.89% |
| Macro F1 (raw) | 85.33% |
| Accepted accuracy | 91.08% |
| Coverage | 89.82% |
| Overall correct rate | 81.81% |
| False acceptance (Non-Coral accepted as coral) | 0.00% |
| False rejection (coral accepted as Non-Coral) | 0.47% |
| Keras/TFLite argmax agreement | 100% |

Threshold 0.73 was selected on validation at a target coverage of at least 90%. Test coverage is measured separately. The false rejection definition excludes Uncertain. Of 420 internal Non-Coral test images, 416 were accepted as Non-Coral and 4 rejected as Uncertain. No accepted coral prediction occurred for those 420 images. This is not a guarantee for unseen objects.

## Limitations

The network classifies whole images; it does not localize objects or identify people, fish or sand as separate classes. Photos of people may be Non-Coral or Uncertain, but confident wrong coral predictions remain possible. The confidence threshold is not a calibrated out-of-distribution detector. Dead and Bleached are more challenging than Non-Coral in the recorded test. The source labels are not independently expert-verified. V2 and V3 use different test splits, so their reported scores are not a controlled head-to-head comparison.

## Release checks

Independent test images (including sand, rocks, algae, people and ordinary non-underwater objects), Android preprocessing parity, model hash verification, on-device inference latency and end-to-end UI behavior remain to be checked. Compare lighter CNN candidates on validation-side deployment metrics if ResNet50 is too slow. Do not tune using the locked external test.

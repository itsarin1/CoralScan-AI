# Model card — V4 EfficientNetV2B0

Selected CNN for academic Android prototype. Four image-level classes: Dead, Bleached, Healthy, Non-Coral. Uncertain is an abstention decision, not a trained class.

| Metric | Result |
|---|---:|
| Validation accuracy / macro F1 | 85.00% / 80.73% |
| Reference test raw accuracy / macro F1 (2535) | 87.34% / 84.65% |
| Reference test policy accuracy / coverage | 86.98% / 99.01% |
| External diagnostic raw accuracy / macro F1 (188) | 76.06% / 69.54% |
| External diagnostic policy accuracy / coverage | 74.47% / 96.81% |
| External diagnostic policy non-coral false acceptance | 18.10% |
| Coralscapes source test raw accuracy / macro F1 (300) | 57.67% / 42.79% |
| Keras/TFLite decision agreement (140) | 100% |
| TFLite size | 11.63 MiB |

External diagnostic gates passed 2/7. Coralscapes source test gates passed 2/7. Dead recall on the latter was 3.57% raw. Generalization is insufficient for reliable field assessment. Labels describe predicted image categories, not percent coral health; confidence is not guaranteed correctness. No new independent external holdout was evaluated in notebook 08. The reference and diagnostic datasets have been used in earlier experiments.

Input RGB float32 NHWC `[1,224,224,3]`, pixel range 0–255, bilinear resize, normalization embedded. Output four probabilities. Temperature 0.9830675192762601, threshold 0.42. TFLite FP16 weights, float32 I/O. CPU parity test is not Android device parity; runtime testing remains pending. See [configuration](deployment/model_config.json) and [results](evaluation/final/final_summary.json).

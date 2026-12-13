# CoralScan AI — Machine learning

**Selected model: V4 EfficientNetV2B0 (CNN).** Academic prototype, not a validated field assessment system. Android integration built successfully at commit `ca6ffe9`; device testing remains pending at the time of this report.

## Research workflow

| Notebook | Purpose |
|---|---|
| [00](notebooks/00_V3_Dataset_Audit.ipynb) | Dataset audit and cleaning |
| [01](notebooks/01_V3_Data_Preparation.ipynb) | Manual review and data export |
| [02](notebooks/02_V3_Model_Development.ipynb) | V3 CNN comparison |
| [03](notebooks/03_V3_Evaluation_Deployment.ipynb) | Historical V3 evaluation |
| [04](notebooks/04_V4_Generalization_Improvement.ipynb) | V4 data preparation |
| [05](notebooks/05_V4_Model_Training.ipynb) | V4 training and additional experiments |
| [06](notebooks/06_V4_Final_Evaluation.ipynb) | Coralscapes external source evaluation |
| [08](notebooks/08_Final_CNN_Optimization.ipynb) | Final CNN comparison, calibration and TFLite export |

Notebook copies omit execution outputs to reduce repository size. Original outputs and weights are retained in the local archive and private Kaggle resources. Notebook 03 has a corrected stray `D` after a loop header. Notebook 04 was downloaded without outputs. These notebooks are historical research snapshots, not a verified end-to-end reproducible pipeline; some require manual review, prior artifacts and private Kaggle inputs. Do not run all notebooks merely to deploy the app.

- [Dataset](DATASET.md)
- [Model card](MODEL_CARD.md)
- [Experiment history](EXPERIMENT_HISTORY.md)
- [Deployment](deployment/README.md)
- [Final evaluation](evaluation/final/final_summary.json)
- [References](references/README.md)

Older V3 reports in `evaluation/training` and `evaluation/testing` are historical, not final V4 results. Transformer exploration is excluded from the CNN deliverable and retained locally.

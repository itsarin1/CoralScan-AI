# Dataset

Original dataset: https://bit.ly/ThreeFoldsGemastik

Final V4 manifest contains 18,292 images. Class order is Dead, Bleached, Healthy, Non-Coral.

| Class | Train | Validation | Calibration | Reference test |
|---|---:|---:|---:|---:|
| Dead | 1651 | 162 | 89 | 350 |
| Bleached | 1973 | 260 | 152 | 341 |
| Healthy | 7345 | 941 | 520 | 1424 |
| Non-Coral | 2250 | 264 | 150 | 420 |
| Total | 13219 | 1627 | 911 | 2535 |

V3 data cleaning addressed exact duplicates and conflicting labels; V4 screened training images and added reviewed NOAA examples. NOAA coral labels are proxies, not clinical or expert confirmation of health. Recorded cross-split group overlap was zero; this does not prove absence of every near duplicate or site overlap. The reference test was previously used in project evaluations and is not a new independent holdout.

Private Kaggle inputs used by notebook 08:
- CoralScan AI V3 Dataset
- CoralScan AI V4 Final Dataset (manifest plus additional NOAA images; requires V3)
- CoralScan AI V4 Model Checkpoint
- CoralScan V4 Diagnostic Dataset (188 images; evaluation only in notebook 08)

The 188-image diagnostic set and Coralscapes source evaluation are distinct from the reference test. Coralscapes was also explored in V4.2; it is not included in the selected V4 training set. Site identity and expert label verification remain limitations. Raw images and private manifests are not redistributed in this package; verify source licenses before sharing.

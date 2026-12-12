# Dataset notes

## Sources

- Original class folders: Dead_corals, bleached_corals, healthy_corals and Non-Coral. The underlying source/license documentation must be checked with the team before redistribution.
- Additional underwater hard negatives: Seatizen Atlas, Hugging Face dataset `lombardata/seatizen_atlas_image_dataset`, with label mapping checked against original annotation metadata. See Notebook 00 for the download and filtering workflow. Confirm the dataset revision, citations and terms before publishing derived data.

## Recorded V3 counts

| Stage | Images |
|---|---:|
| Original audit | 43,228 |
| Conflicting label entries excluded | 25,109 |
| Further duplicate entries removed | 276 |
| Clean original dataset | 17,843 |
| Additional candidates | 1,528 |
| Transfer archive | 19,371 |
| Human-verified additions used for training | 141 |
| Final dataset | 17,984 |

The auxiliary screening gate did not pass: the check set contained only two confirmed coral examples, below the required five. No pseudo-labels were used. Additional accepted samples were assigned to training only.

| Class | Train | Validation | Test |
|---|---:|---:|---:|
| Dead | 1,679 | 251 | 350 |
| Bleached | 1,906 | 360 | 341 |
| Healthy | 7,223 | 1,366 | 1,424 |
| Non-Coral | 2,250 | 414 | 420 |
| Total | 13,058 | 2,391 | 2,535 |

Related source crops, exact hashes and near dHashes are grouped before splitting. Unknown original source IDs and residual label uncertainty limit the assurance against leakage. The locked test set contains original images only, not the new Seatizen candidates. The independent external test has not been run.

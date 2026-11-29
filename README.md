---
language:
- en
license: mit
base_model: SCUT-DLVCLab/lilt-roberta-en-base
pipeline_tag: token-classification
datasets:
- Satyamkarn100/FinDoc-AI
tags:
- document-ai
- invoice-extraction
- lilt
- token-classification
- ner
- doctr
- fatura
- findocai
model-index:
- name: findocai-lilt-fatura
  results:
  - task:
      type: token-classification
      name: Invoice Information Extraction (NER)
    dataset:
      name: FATURA (Layout-Disjoint Test Split)
      type: Satyamkarn100/FinDoc-AI
      split: test_disjoint_2000
    metrics:
    - type: f1
      value: 0.9422
      name: Micro F1 (seqeval)
    - type: precision
      value: 0.9375
      name: Micro Precision
    - type: recall
      value: 0.9471
      name: Micro Recall
  - task:
      type: token-classification
      name: Invoice Information Extraction (NER)
    dataset:
      name: FATURA (In-Layout Holdout Split)
      type: Satyamkarn100/FinDoc-AI
      split: test_inlayout_640
    metrics:
    - type: f1
      value: 1.0
      name: Micro F1 (seqeval)
---

# FinDocAI — LiLT-RoBERTa for Invoice Information Extraction

`findocai-lilt-fatura` is a fine-tuned **[SCUT-DLVCLab/lilt-roberta-en-base](https://huggingface.co/SCUT-DLVCLab/lilt-roberta-en-base)** token classification model built for structured key-value extraction from invoices as part of the **FinDocAI** platform.

Unlike naive random-split baselines that inflate accuracy through template memorization, this model is trained and benchmarked on **strictly layout-disjoint template splits** over real **docTR OCR** outputs from 10,000 FATURA invoices.

---

## Model Overview

| Property | Value |
| :--- | :--- |
| **Base Architecture** | `SCUT-DLVCLab/lilt-roberta-en-base` (Language-Independent Layout Transformer) |
| **Task** | Token Classification (Canonical BIO Entity Extraction) |
| **OCR Engine** | Precomputed **docTR** word-level detections (`[x0, y0, x1, y1]` normalized to `0–1000`, top-left origin) |
| **Dataset Source** | [Satyamkarn100/FinDoc-AI](https://huggingface.co/datasets/Satyamkarn100/FinDoc-AI) (FATURA 10K) |
| **Best Checkpoint** | Epoch 4 (Validation Micro F1: `0.9625`) |
| **Hardware** | Kaggle 2× Tesla T4 GPUs (`fp16`) |

---

## Dataset & Zero-Leakage Split Strategy

To separate layout memorization from true structural generalization, templates (`template_id`) are strictly isolated across `train`, `val`, and `test_disjoint` (verified with zero template-ID overlap assertions):

| Split | Invoices | Template Overlap with Train | Purpose |
| :--- | :---: | :---: | :--- |
| **Train** | 5,760 | — | Model fine-tuning |
| **Validation** | 1,600 | 0% (Unseen) | Checkpoint selection (`metric_for_best_model="f1"`) |
| **Test (In-Layout Holdout)** | 640 | 100% (Seen) | Measures performance on known vendor layouts |
| **Test (Layout-Disjoint)** | 2,000 | 0% (Unseen) | Primary benchmark for unseen invoice generalization |

### Alignment & Preprocessing
* **Coordinate Alignment:** Raw FATURA annotations (bottom-left PDF origin) are converted to top-left `0–1000` integer coordinates (`flip_y=True`) to match docTR OCR boxes and LiLT 2D spatial embeddings.
* **BIO Labeling:** OCR words are mapped to canonical entity fields via vectorized Intersection-over-Word-Area (IoA ≥ 0.50), resolving overlapping spans by highest overlap score.
* **Long Documents:** Tokenized via `LayoutLMv3Tokenizer` with a 512-token sliding window (`stride=128`) and `-100` masking on non-initial subwords.

---

## Evaluation Results (`seqeval` Entity-Level)

### Overall Benchmark

| Split | Entities | Micro Precision | Micro Recall | Micro F1 | Macro F1 |
| :--- | :---: | :---: | :---: | :---: | :---: |
| **In-Layout Test (640 docs)** | 6,863 | `1.0000` | `1.0000` | **`1.0000`** | `1.0000` |
| **Layout-Disjoint Test (2,000 docs)** | 23,160 | `0.9375` | `0.9471` | **`0.9422`** | `0.9016` |

### Per-Entity Performance (Layout-Disjoint Test — 2,000 Unseen Invoices)

| Entity | Precision | Recall | F1-Score | Support |
| :--- | :---: | :---: | :---: | :---: |
| `DATE` | 1.0000 | 1.0000 | **1.0000** | 2,000 |
| `NUMBER` | 1.0000 | 1.0000 | **1.0000** | 2,000 |
| `SELLER_EMAIL` | 1.0000 | 1.0000 | **1.0000** | 1,200 |
| `DUE_DATE` | 1.0000 | 1.0000 | **1.0000** | 800 |
| `TAX` | 1.0000 | 1.0000 | **1.0000** | 800 |
| `TOTAL_WORDS` | 1.0000 | 1.0000 | **1.0000** | 830 |
| `NOTE` | 1.0000 | 1.0000 | **1.0000** | 656 |
| `SELLER_SITE` | 1.0000 | 1.0000 | **1.0000** | 600 |
| `CONDITIONS` | 1.0000 | 1.0000 | **1.0000** | 481 |
| `PAYMENT_DETAILS` | 1.0000 | 1.0000 | **1.0000** | 288 |
| `PO_NUMBER` | 1.0000 | 1.0000 | **1.0000** | 200 |
| `TOTAL` | 0.9994 | 0.9994 | **0.9994** | 1,800 |
| `SELLER_ADDRESS` | 0.9994 | 0.9994 | **0.9994** | 1,708 |
| `SUB_TOTAL` | 0.9988 | 1.0000 | **0.9994** | 1,598 |
| `AMOUNT_DUE` | 0.9950 | 1.0000 | **0.9975** | 199 |
| `SELLER_NAME` | 0.9685 | 1.0000 | **0.9840** | 1,600 |
| `TITLE` | 0.9296 | 0.9529 | **0.9411** | 1,400 |
| `CUSTOMER` | 0.8873 | 0.8894 | **0.8883** | 2,460 |
| `SHIP_TO` | 0.7838 | 0.8807 | **0.8294** | 1,140 |
| `DISCOUNT` | 0.6250 | 0.6250 | **0.6250** | 400 |
| `GSTIN` | 0.5000 | 0.6667 | **0.5714** | 600 |
| `GSTIN_SELLER` | 0.0000 | 0.0000 | **0.0000** | 400 |

Full classification reports and metrics JSON are bundled in [`classification_reports.txt`](./classification_reports.txt) and [`eval_metrics.json`](./eval_metrics.json).

---

## Training Hyperparameters

* **Epochs:** 5 (best checkpoint selected at Epoch 4)
* **Learning Rate:** `5e-5` with 10% linear warmup
* **Effective Batch Size:** 32 (`per_device_train_batch_size=8`, `gradient_accumulation_steps=2`, 2× T4 GPUs)
* **Weight Decay:** `0.01`
* **Precision:** FP16

---

## Quick Usage

> **Note:** Input bounding boxes must be integers normalized to `[0, 1000]` with a **top-left origin** (`[x0, y0, x1, y1]`).

```python
import torch
from transformers import AutoModelForTokenClassification, AutoTokenizer

MODEL_ID = "Satyamkarn100/findocai-lilt-fatura"

tokenizer = AutoTokenizer.from_pretrained(MODEL_ID)
model = AutoModelForTokenClassification.from_pretrained(MODEL_ID)
model.eval()

# Example OCR output (words + 0-1000 normalized top-left bounding boxes)
words = ["INVOICE", "#", "INV-2026-001", "Date:", "15-Nov-2026", "Total", "$1,250.00"]
boxes = [
    [50, 40, 180, 65],
    [185, 40, 200, 65],
    [205, 40, 360, 65],
    [50, 90, 110, 115],
    [120, 90, 260, 115],
    [650, 780, 730, 805],
    [750, 780, 890, 805],
]

encoding = tokenizer(
    words,
    boxes=boxes,
    return_tensors="pt",
    truncation=True,
    max_length=512,
)

with torch.no_grad():
    logits = model(**encoding).logits
    pred_ids = logits.argmax(dim=-1)[0].tolist()

word_ids = encoding.word_ids(batch_index=0)
seen = set()
for idx, wid in enumerate(word_ids):
    if wid is not None and wid not in seen:
        seen.add(wid)
        print(f"{words[wid]:<15} -> {model.config.id2label[pred_ids[idx]]}")
```

---

## Known Limitations & Error Analysis

* **Synthetic Benchmark Domain:** FATURA consists of clean, digitally rendered synthetic invoices. Performance on noisy, skewed, or mobile-captured real-world invoices will depend heavily on OCR quality and benefits from downstream validation (`sub_total - discount + tax ≈ total`).
* **Rare / Granular Tax IDs (`GSTIN_SELLER`):** Limited template diversity for `GSTIN_SELLER` in training causes the model to predict generic `GSTIN` tags on unseen layouts (`0.0000` F1 for `GSTIN_SELLER`). In production, FinDocAI resolves seller vs. buyer tax IDs via 15-character GSTIN regex matching and spatial proximity to seller/customer blocks.
* **Address Block Ambiguity (`CUSTOMER` vs. `SHIP_TO`):** On unseen layouts where billing and shipping columns are swapped or unlabeled, the model occasionally confuses `CUSTOMER` (`0.8883`) and `SHIP_TO` (`0.8294`).
* **Discount Formatting (`DISCOUNT`):** Unseen discount label styles account for the drop to `0.6250` F1.

---

## Author

Developed by **Satyam Karn** as part of **FinDocAI** (`Satyamkarn100`).

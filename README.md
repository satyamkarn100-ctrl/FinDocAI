---
language:
- en
license: mit
library_name: transformers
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

`findocai-lilt-fatura` is a fine-tuned **[SCUT-DLVCLab/lilt-roberta-en-base](https://huggingface.co/SCUT-DLVCLab/lilt-roberta-en-base)** token classification model built for structured key-value extraction from invoices inside the **FinDocAI** platform.

Unlike random-split baselines that inflate scores via template memorization, this model is trained and evaluated on **strictly layout-disjoint template splits** over real **docTR OCR** word detections from 10,000 FATURA invoices — achieving **`0.9422` entity-level Micro F1** on 2,000 completely unseen invoice layouts.

---

## Model Overview

| Property | Value |
| :--- | :--- |
| **Model ID** | `Satyamkarn100/findocai-lilt-fatura` |
| **Base Architecture** | `SCUT-DLVCLab/lilt-roberta-en-base` (Language-Independent Layout Transformer) |
| **Task** | Token Classification (Canonical BIO Entity Extraction, 22 Entity Types) |
| **OCR Engine** | Precomputed **docTR** word detections (`[x0, y0, x1, y1]` normalized to `0–1000`, top-left origin) |
| **Dataset** | [Satyamkarn100/FinDoc-AI](https://huggingface.co/datasets/Satyamkarn100/FinDoc-AI) (FATURA 10K) |
| **Best Checkpoint** | Epoch 4 (Validation Micro F1: `0.9625`) |
| **Training Hardware** | Kaggle 2× Tesla T4 GPUs (`fp16`) |
| **License** | MIT |

---

## Supported Entity Schema (22 Classes)

| Category | Entities |
| :--- | :--- |
| **Invoice Metadata** | `TITLE`, `NUMBER`, `PO_NUMBER`, `DATE`, `DUE_DATE` |
| **Seller Details** | `SELLER_NAME`, `SELLER_ADDRESS`, `SELLER_EMAIL`, `SELLER_SITE`, `GSTIN_SELLER` |
| **Buyer & Shipping** | `CUSTOMER`, `SHIP_TO`, `GSTIN` |
| **Financials & Totals** | `SUB_TOTAL`, `DISCOUNT`, `TAX`, `TOTAL`, `AMOUNT_DUE`, `TOTAL_WORDS` |
| **Terms & Notes** | `PAYMENT_DETAILS`, `CONDITIONS`, `NOTE` |

---

## Dataset & Zero-Leakage Split Strategy

To separate layout memorization from genuine structural generalization, invoice templates (`template_id`) are strictly isolated across `train`, `val`, and `test_disjoint` with programmatic zero-overlap assertions:

| Split | Invoices | Template Overlap with Train | Purpose |
| :--- | :---: | :---: | :--- |
| **Train** | 5,760 | — | Model fine-tuning |
| **Validation** | 1,600 | 0% (Unseen) | Checkpoint selection (`metric_for_best_model="f1"`) |
| **Test (In-Layout Holdout)** | 640 | 100% (Seen) | Benchmark on known vendor templates |
| **Test (Layout-Disjoint)** | 2,000 | 0% (Unseen) | Primary benchmark for unseen template generalization |

### Preprocessing & Label Alignment
* **Coordinate Alignment:** Raw FATURA annotations (bottom-left PDF origin) are transformed to top-left `0–1000` integer coordinates (`flip_y=True`) to match docTR OCR bounding boxes and LiLT's 2D spatial embeddings.
* **BIO Label Assignment:** OCR words are aligned to ground-truth entity spans using vectorized Intersection-over-Word-Area (`IoA ≥ 0.50`), breaking ties by highest overlap score.
* **Long-Document Handling:** Tokenized using `LayoutLMv3Tokenizer` with a 512-token sliding window (`stride=128`) and `-100` label masking on non-initial subwords.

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

Full reports and raw metrics are included in [`classification_reports.txt`](./classification_reports.txt) and [`eval_metrics.json`](./eval_metrics.json).

---

## Quick Usage (with BIO Entity Merging)

> **Important:** Bounding boxes must be integer coordinates normalized and clamped to `[0, 1000]` using a **top-left origin** (`[x0, y0, x1, y1]`).

```python
import torch
from transformers import AutoModelForTokenClassification, AutoTokenizer

MODEL_ID = "Satyamkarn100/findocai-lilt-fatura"

tokenizer = AutoTokenizer.from_pretrained(MODEL_ID)
model = AutoModelForTokenClassification.from_pretrained(MODEL_ID)
model.eval()

def clamp_box(box):
    return [max(0, min(1000, int(c))) for c in box]

def merge_bio_entities(words, labels):
    entities = {}
    current_label, current_tokens = None, []

    def flush():
        if current_label and current_tokens:
            entities.setdefault(current_label, []).append(" ".join(current_tokens))

    for word, tag in zip(words, labels):
        if tag.startswith("B-"):
            flush()
            current_label = tag[2:]
            current_tokens = [word]
        elif tag.startswith("I-") and current_label == tag[2:]:
            current_tokens.append(word)
        else:
            flush()
            current_label, current_tokens = None, []
    flush()
    return entities

# Example OCR output (words + 0–1000 top-left normalized boxes)
words = ["INVOICE", "#", "INV-2026-001", "Date:", "15-Nov-2026", "Total", "$1,250.00"]
boxes = [
    clamp_box(b) for b in [
        [50, 40, 180, 65],
        [185, 40, 200, 65],
        [205, 40, 360, 65],
        [50, 90, 110, 115],
        [120, 90, 260, 115],
        [650, 780, 730, 805],
        [750, 780, 890, 805],
    ]
]

encoding = tokenizer(
    words,
    boxes=boxes,
    return_tensors="pt",
    truncation=True,
    max_length=512,
)

with torch.no_grad():
    pred_ids = model(**encoding).logits.argmax(dim=-1)[0].tolist()

# Deduplicate subwords (keep first subword prediction per word)
word_ids = encoding.word_ids(batch_index=0)
word_labels = ["O"] * len(words)
seen = set()
for idx, wid in enumerate(word_ids):
    if wid is not None and wid not in seen:
        seen.add(wid)
        word_labels[wid] = model.config.id2label[pred_ids[idx]]

print(merge_bio_entities(words, word_labels))
```

---

## Production Pipeline Integration (FinDocAI)

Inside the **FinDocAI** FastAPI deep learning service, `findocai-lilt-fatura` runs as part of an end-to-end extraction pipeline:

1. **OCR Extraction:** Extract word texts and bounding boxes from uploaded PDFs/images using **docTR**.
2. **Normalization & Clamping:** Convert coordinates to top-left `[0, 1000]` integers and clamp out-of-bounds values.
3. **Tokenization & Chunking:** Align subwords to word boxes via `word_ids()`, chunking long invoices across 512-token windows with `[0, 0, 0, 0]` special-token boxes.
4. **LiLT Inference:** Run parallel text + 2D layout streams via BiACM cross-modal attention.
5. **Post-Processing:** Deduplicate subwords, merge BIO spans into structured JSON, and apply deterministic checks (such as GSTIN regex disambiguation and `sub_total - discount + tax ≈ total` validation).

---

## Training Hyperparameters

| Hyperparameter | Value |
| :--- | :--- |
| **Epochs** | 5 (Best checkpoint: Epoch 4) |
| **Learning Rate** | `5e-5` (10% linear warmup) |
| **Effective Batch Size** | 32 (`per_device_train_batch_size=8`, `gradient_accumulation_steps=2`, 2× T4 GPUs) |
| **Weight Decay** | `0.01` |
| **Precision** | `fp16` |
| **Max Sequence Length** | 512 (`stride=128`) |

---

## Known Limitations & Error Analysis

* **Synthetic Benchmark Domain:** FATURA consists of clean, digitally rendered synthetic invoices. Real-world noisy scans, skewed captures, or mobile photos depend heavily on OCR accuracy and benefit from downstream rule-based verification (`sub_total - discount + tax ≈ total`).
* **Rare Tax ID Disambiguation (`GSTIN_SELLER`):** Limited template diversity for `GSTIN_SELLER` causes the model to fall back to generic `GSTIN` predictions on unseen layouts (`0.0000` F1 for `GSTIN_SELLER`). In FinDocAI, seller vs. buyer GSTINs are resolved using 15-character regex matching paired with spatial proximity to seller/customer blocks.
* **Address Block Ambiguity (`CUSTOMER` vs. `SHIP_TO`):** On unseen layouts where billing and shipping blocks are swapped or lack explicit headers, occasional confusion occurs between `CUSTOMER` (`0.8883`) and `SHIP_TO` (`0.8294`).
* **Discount Label Variance (`DISCOUNT`):** Unseen discount phrasing accounts for the drop to `0.6250` F1.

---

## Citation

```bibtex
@misc{karn2026findocai_lilt_fatura,
  title  = {FinDocAI: LiLT-RoBERTa for Layout-Disjoint Invoice Information Extraction},
  author = {Satyam Karn},
  year   = {2026},
  url    = {[https://huggingface.co/Satyamkarn100/findocai-lilt-fatura](https://huggingface.co/Satyamkarn100/findocai-lilt-fatura)}
}
```

---

## Author

Developed by **Satyam Karn** (`Satyamkarn100`) as part of the **FinDocAI** platform.

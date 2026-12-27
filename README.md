# FinDocAI — AI-Powered Invoice Extraction & Fintech Analytics Platform

**FinDocAI** is a full-stack document intelligence platform that automates structured key-value extraction from financial invoices. It pairs a **Java 21 / Spring Boot** gatekeeper backend and **Next.js** web interface with a dedicated **Python FastAPI** deep learning microservice powered by **docTR OCR** and a custom fine-tuned **LiLT-RoBERTa** model ([`Satyamkarn100/findocai-lilt-fatura`](https://huggingface.co/Satyamkarn100/findocai-lilt-fatura)).

---

## Tech Stack & Architecture

FinDocAI follows a **Gatekeeper + Private AI Microservice** architecture where the Spring Boot backend handles authentication, security, validation, and PostgreSQL persistence, while offloading OCR and transformer inference to a decoupled FastAPI service.

| Layer | Technology | Responsibility |
| :--- | :--- | :--- |
| **Frontend** | Next.js (App Router), React, JavaScript | User authentication UI, invoice upload workflow, structured result & analytics views (`localhost:3000`) |
| **Core Backend (Gatekeeper)** | Java 21, Spring Boot, Spring Security, Spring Data JPA / Hibernate | REST APIs, Argon2id password/OTP security, OTP verification, validation, DB persistence, and DL service orchestration (`localhost:8080`) |
| **Database** | PostgreSQL (`findoc_db`) | Relational storage for users, verification state, and extracted invoice records |
| **AI / DL Microservice** | Python, FastAPI, PyTorch, Hugging Face Transformers, docTR | OCR word/bounding-box extraction, 0–1000 spatial normalization, LiLT token classification, and BIO span post-processing |
| **Fine-Tuned Model** | `Satyamkarn100/findocai-lilt-fatura` (`lilt-roberta-en-base`) | Layout-aware 22-class invoice entity extraction trained on layout-disjoint FATURA splits |

### End-to-End Architecture Flow

1. **Client (`Next.js`)** sends authenticated requests and invoice uploads to the **Spring Boot** backend (CORS configured for `http://localhost:3000`).
2. **Gatekeeper Backend (`Spring Boot + Spring Security`)** handles user signup, Argon2id hashing, OTP verification, request validation, and persistence in **PostgreSQL (`findoc_db`)**.
3. **Private AI Service (`FastAPI`)** receives validated documents from the backend, runs the **8-stage docTR + LiLT pipeline**, and returns clean structured JSON fields for storage and frontend display.

---

## Backend Authentication & Security (Implemented)

The core backend implements a decoupled **Signup + OTP Verification** flow with hardened cryptographic defaults:

* **Password & OTP Hashing:** Uses `Argon2PasswordEncoder` (16-byte salt, 32-byte hash, 1 thread, 16 MB memory, 2 iterations) for both user passwords and 6-digit OTP codes — raw OTPs are never stored in PostgreSQL.
* **Secure OTP Lifecycle:**
  * Generated via `java.security.SecureRandom` (6-digit numeric code).
  * **5-minute expiration** (`otpExpiry`) enforced at verification time.
  * **Brute-force protection:** Maximum **3 failed attempts** (`otpAttempts`) before locking verification and requiring re-registration.
  * **Re-registration handling:** Unverified accounts can re-register to refresh credentials and OTP; verified accounts (`enabled = true`) are protected against duplicate registration.
  * **Post-verification cleanup:** Clears `otpCode`, `otpExpiry`, and `otpAttempts` immediately upon activation.
* **Clean DTO Decoupling:** Separate request/response contracts (`SignupRequestDto` / `SignupResponseDto` and `VerifyOtpRequestDto` / `VerifyOtpResponse`) so signup and verification payloads can evolve independently (e.g., adding JWT tokens to verification/login later).

### Auth API Endpoints

| Method | Endpoint | Request DTO | Response DTO | Status |
| :--- | :--- | :--- | :--- | :---: |
| `POST` | `/api/users/register` | `SignupRequestDto` (`fullName`, `email`, `password`) | `SignupResponseDto` (`email`, `enabled`, `message`) | Verified |
| `POST` | `/api/users/register/verify-otp` | `VerifyOtpRequestDto` (`email`, `otp`) | `VerifyOtpResponse` (`email`, `enabled`, `message`) | Verified |

**Example — Register (`POST /api/users/register`):**
```json
{
  "fullName": "Satyam Karn",
  "email": "user@example.com",
  "password": "StrongPassword@123"
}
```

**Example — Verify OTP (`POST /api/users/register/verify-otp`):**
```json
{
  "email": "user@example.com",
  "otp": "705814"
}
```

**Response (`200 OK`):**
```json
{
  "email": "user@example.com",
  "enabled": true,
  "message": "Email verified successfully"
}
```

---

## AI / Deep Learning Service (8-Stage Extraction Pipeline)

Inside the FastAPI deep learning service, each uploaded invoice goes through an 8-stage pipeline:

1. **docTR OCR Extraction:** Detects word strings and normalized bounding boxes from uploaded PDF/image invoices.
2. **Coordinate Normalization & Clamping:** Converts coordinates to top-left integer boxes in `[0, 1000]` and clamps out-of-range values to prevent embedding index crashes.
3. **Subword Tokenization & Alignment:** Tokenizes words with `LayoutLMv3Tokenizer` and aligns word-level boxes to subwords using `word_ids()`.
4. **Sliding-Window Chunking:** Splits long documents into 512-token chunks (`stride=128`) with `[0, 0, 0, 0]` bounding boxes assigned to special tokens.
5. **LiLT Forward Pass:** Runs parallel text and 2D layout streams fused via Bidirectional Attention Complementation Mechanism (BiACM).
6. **Logits & Tag Decoding:** Applies `argmax` over token logits and maps class indices via `id2label`.
7. **Subword Deduplication:** Keeps the first subword prediction per word using `word_ids()`.
8. **BIO Span Merging & Validation:** Merges `B-`/`I-` sequences into structured JSON entities, paired with rule-based checks (GSTIN regex/proximity resolution and financial arithmetic verification `sub_total - discount + tax ≈ total`).

---

## Fine-Tuned Model Overview (`findocai-lilt-fatura`)

`findocai-lilt-fatura` is a fine-tuned **[SCUT-DLVCLab/lilt-roberta-en-base](https://huggingface.co/SCUT-DLVCLab/lilt-roberta-en-base)** token classification model trained and benchmarked on **strictly layout-disjoint template splits** over real **docTR OCR** outputs from 10,000 FATURA invoices.

| Property | Value |
| :--- | :--- |
| **Hugging Face Model** | [`Satyamkarn100/findocai-lilt-fatura`](https://huggingface.co/Satyamkarn100/findocai-lilt-fatura) |
| **Base Architecture** | `SCUT-DLVCLab/lilt-roberta-en-base` (Language-Independent Layout Transformer) |
| **Task** | Token Classification (Canonical BIO Entity Extraction, 22 Entity Types) |
| **Dataset Source** | [`Satyamkarn100/FinDoc-AI`](https://huggingface.co/datasets/Satyamkarn100/FinDoc-AI) (FATURA 10K) |
| **Best Checkpoint** | Epoch 4 (Validation Micro F1: `0.9625`) |
| **Training Hardware** | Kaggle 2× Tesla T4 GPUs (`fp16`) |
| **License** | MIT |

### Dataset & Zero-Leakage Split Strategy

To separate template memorization from true structural generalization, invoice templates (`template_id`) are strictly isolated across splits with programmatic zero-overlap assertions:

| Split | Invoices | Template Overlap with Train | Purpose |
| :--- | :---: | :---: | :--- |
| **Train** | 5,760 | — | Model fine-tuning |
| **Validation** | 1,600 | 0% (Unseen) | Checkpoint selection (`metric_for_best_model="f1"`) |
| **Test (In-Layout Holdout)** | 640 | 100% (Seen) | Measures performance on known vendor layouts |
| **Test (Layout-Disjoint)** | 2,000 | 0% (Unseen) | Primary benchmark for unseen invoice generalization |

* **Coordinate Alignment:** Raw FATURA bottom-left PDF boxes are flipped (`flip_y=True`) and normalized to top-left `0–1000` integer coordinates to match docTR and LiLT embeddings.
* **BIO Labeling:** OCR words are mapped to ground-truth entity boxes via vectorized Intersection-over-Word-Area (`IoA ≥ 0.50`), breaking ties by highest overlap.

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

### Training Hyperparameters

* **Epochs:** 5 (best checkpoint selected at Epoch 4)
* **Learning Rate:** `5e-5` with 10% linear warmup
* **Effective Batch Size:** 32 (`per_device_train_batch_size=8`, `gradient_accumulation_steps=2`, 2× T4 GPUs)
* **Weight Decay:** `0.01`
* **Precision:** `fp16`

---

## Quick Model Inference Example

> **Note:** Input bounding boxes must be integers normalized and clamped to `[0, 1000]` with a **top-left origin** (`[x0, y0, x1, y1]`).

```python
import torch
from transformers import AutoModelForTokenClassification, AutoTokenizer

MODEL_ID = "Satyamkarn100/findocai-lilt-fatura"

tokenizer = AutoTokenizer.from_pretrained(MODEL_ID)
model = AutoModelForTokenClassification.from_pretrained(MODEL_ID)
model.eval()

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

## Known Model Limitations & Production Mitigations

* **Synthetic Benchmark Domain:** FATURA consists of digitally rendered synthetic invoices. Performance on skewed or mobile-captured real-world scans depends on OCR quality and benefits from downstream validation (`sub_total - discount + tax ≈ total`).
* **Granular Tax IDs (`GSTIN_SELLER`):** Limited training template diversity causes fallback to generic `GSTIN` predictions on unseen layouts (`0.0000` F1 for `GSTIN_SELLER`). FinDocAI resolves seller vs. buyer tax IDs using 15-character GSTIN regex matching and spatial proximity to seller/customer blocks.
* **Address Block Ambiguity (`CUSTOMER` vs. `SHIP_TO`):** Swapped or unlabeled billing/shipping columns occasionally cause overlap between `CUSTOMER` (`0.8883`) and `SHIP_TO` (`0.8294`).
* **Discount Formatting (`DISCOUNT`):** Unseen discount label styles account for the drop to `0.6250` F1.

---

## Development Roadmap

### Completed
* [x] Zero-leakage layout-disjoint dataset pipeline and `findocai-lilt-fatura` fine-tuning (`0.9422` unseen Micro F1)
* [x] Model published to Hugging Face Hub (`Satyamkarn100/findocai-lilt-fatura`) with verified inference pipeline
* [x] Spring Boot + PostgreSQL (`findoc_db`) backend foundation with `Argon2PasswordEncoder`
* [x] Decoupled Signup & 6-digit OTP verification APIs (`/api/users/register`, `/api/users/register/verify-otp`) verified end-to-end

### In Progress / Next Up
* [ ] DTO Bean Validation (`@Valid`) and Global Exception Handler (`@RestControllerAdvice`) for clean `400` responses
* [ ] Real OTP email delivery (SMTP) + Resend OTP rate-limited flow
* [ ] Login & JWT authentication with locked-down `SecurityConfig` routes
* [ ] Next.js frontend integration for Auth + Invoice Upload & Extraction Dashboard
* [ ] Spring Boot ↔ FastAPI invoice upload orchestration & PostgreSQL persistence
* [ ] v2 enhancements: `@Async` extraction jobs, SHA-256 document deduplication, and `Bucket4j` rate limiting

---

## Author

Developed by **Satyam Karn** (`Satyamkarn100` / `satyamkarn100-ctrl`).

import os
import torch
from transformers import AutoModelForTokenClassification, AutoTokenizer

from app.config import MAX_LENGTH, MODEL_ID
from app.schemas import ExtractedEntity

# Read Hugging Face token loaded by app/config.py
HF_TOKEN = os.getenv("HF_TOKEN")


class LiLTInference:
    """Runs LiLT token classification inference on OCR words and bounding boxes."""

    def __init__(self) -> None:
        """Load tokenizer, fine-tuned model, and label mapping onto CPU/GPU."""
        self.model_id = MODEL_ID
        self.device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
        self.max_chunk_tokens = MAX_LENGTH - 2  # Reserve 2 slots for CLS and SEP

        self.tokenizer = AutoTokenizer.from_pretrained(self.model_id, token=HF_TOKEN)
        self.model = AutoModelForTokenClassification.from_pretrained(self.model_id, token=HF_TOKEN)
        self.model.to(self.device)
        self.model.eval()

        self.id2label = self.model.config.id2label

    def _clamp_bboxes(self, bboxes: list[list[int]]) -> list[list[int]]:
        """Keep every bounding box coordinate within LiLT's [0, 1000] range."""
        safe_bboxes: list[list[int]] = []

        for box in bboxes:
            clean_box: list[int] = []
            for coord in box:
                if coord < 0:
                    coord = 0
                elif coord > 1000:
                    coord = 1000
                clean_box.append(coord)
            safe_bboxes.append(clean_box)

        return safe_bboxes

    def _prepare_chunks(
        self,
        words: list[str],
        safe_bboxes: list[list[int]],
    ) -> list[tuple[list[int], list[list[int]], list[int | None]]]:
        """Tokenize words, align bounding boxes, and split into fixed-size chunks."""
        encoding = self.tokenizer(
            words,
            boxes=safe_bboxes,
            add_special_tokens=False,
            truncation=False,
        )

        input_ids = encoding["input_ids"]
        aligned_bboxes = encoding["bbox"]
        word_ids = encoding.word_ids()

        # Slice sequences so each chunk fits inside the 512-token limit
        chunks = []
        for i in range(0, len(input_ids), self.max_chunk_tokens):
            end = i + self.max_chunk_tokens
            chunks.append((input_ids[i:end], aligned_bboxes[i:end], word_ids[i:end]))

        return chunks

    def predict_page(
        self,
        words: list[str],
        bboxes: list[list[int]],
    ) -> list[dict]:
        """Predict BIO tag and confidence score for each OCR word on a page."""
        if not words:
            return []
        if len(words) != len(bboxes):
            raise ValueError("words and bboxes must have the same length.")

        safe_bboxes = self._clamp_bboxes(bboxes)
        chunks = self._prepare_chunks(words, safe_bboxes)

        cls_id = self.tokenizer.cls_token_id
        sep_id = self.tokenizer.sep_token_id

        results: list[dict] = []
        prev_word_idx: int | None = None

        for chunk_ids, chunk_boxes, chunk_wids in chunks:
            # Frame chunk with CLS/SEP tokens and dummy [0, 0, 0, 0] boxes
            ids = [cls_id] + chunk_ids + [sep_id]
            boxes = [[0, 0, 0, 0]] + chunk_boxes + [[0, 0, 0, 0]]
            wids = [None] + chunk_wids + [None]
            attention_mask = [1] * len(ids)

            # Build batched PyTorch tensors (batch size = 1)
            input_ids_t = torch.tensor([ids], dtype=torch.long, device=self.device)
            boxes_t = torch.tensor([boxes], dtype=torch.long, device=self.device)
            attention_mask_t = torch.tensor([attention_mask], dtype=torch.long, device=self.device)

            # Run forward pass without gradient tracking
            with torch.no_grad():
                outputs = self.model(
                    input_ids=input_ids_t,
                    bbox=boxes_t,
                    attention_mask=attention_mask_t,
                )

            # Convert logits to probabilities and pick top score + label ID per token
            probs = torch.softmax(outputs.logits, dim=-1)[0]
            conf_scores, pred_ids = torch.max(probs, dim=-1)
            conf_scores = conf_scores.tolist()
            pred_ids = pred_ids.tolist()

            # Keep only the first subword prediction for each original word
            for pred_id, conf, word_idx in zip(pred_ids, conf_scores, wids):
                if word_idx is None or word_idx == prev_word_idx:
                    continue
                results.append({
                    "word": words[word_idx],
                    "tag": self.id2label[pred_id],
                    "confidence": round(conf, 4),
                    "bbox": safe_bboxes[word_idx],
                })
                prev_word_idx = word_idx

        return results

    def _save_entity(
        self,
        entities: dict[str, list[ExtractedEntity]],
        label: str | None,
        tokens: list[str],
        scores: list[float],
        boxes: list[list[int]],
        page: int,
    ) -> None:
        """Build one ExtractedEntity with merged text, average confidence, and union bbox."""
        if label is None or not tokens:
            return

        avg_conf = round(sum(scores) / len(scores), 4)

        # Combine all word boxes into one outer box covering the full entity
        x0 = min(box[0] for box in boxes)
        y0 = min(box[1] for box in boxes)
        x1 = max(box[2] for box in boxes)
        y1 = max(box[3] for box in boxes)

        entity = ExtractedEntity(
            field=label,
            text=" ".join(tokens),
            confidence=avg_conf,
            bbox=[x0, y0, x1, y1],
            page=page,
        )

        if label not in entities:
            entities[label] = []
        entities[label].append(entity)

    def _merge_bio_entities(
        self,
        tagged_words: list[dict],
        page: int = 0,
    ) -> dict[str, list[ExtractedEntity]]:
        """Group consecutive BIO-tagged words into ExtractedEntity objects."""
        entities: dict[str, list[ExtractedEntity]] = {}
        current_label: str | None = None
        current_tokens: list[str] = []
        current_scores: list[float] = []
        current_boxes: list[list[int]] = []

        for item in tagged_words:
            word = item["word"]
            tag = item["tag"]
            conf = item["confidence"]
            box = item["bbox"]

            if tag == "O":
                self._save_entity(entities, current_label, current_tokens, current_scores, current_boxes, page)
                current_label, current_tokens, current_scores, current_boxes = None, [], [], []

            elif tag.startswith("B-"):
                self._save_entity(entities, current_label, current_tokens, current_scores, current_boxes, page)
                current_label = tag[2:]
                current_tokens = [word]
                current_scores = [conf]
                current_boxes = [box]

            elif tag.startswith("I-"):
                label = tag[2:]
                if current_label == label:
                    current_tokens.append(word)
                    current_scores.append(conf)
                    current_boxes.append(box)
                else:
                    # Treat an orphan I- tag as the start of a new entity
                    self._save_entity(entities, current_label, current_tokens, current_scores, current_boxes, page)
                    current_label = label
                    current_tokens = [word]
                    current_scores = [conf]
                    current_boxes = [box]

            else:
                self._save_entity(entities, current_label, current_tokens, current_scores, current_boxes, page)
                current_label, current_tokens, current_scores, current_boxes = None, [], [], []

        # Save the final entity after the loop ends
        self._save_entity(entities, current_label, current_tokens, current_scores, current_boxes, page)
        return entities

    def extract_entities(
        self,
        words: list[str],
        bboxes: list[list[int]],
        page: int = 0,
    ) -> dict[str, list[ExtractedEntity]]:
        """Run full page inference and return schema-ready entities."""
        tagged_words = self.predict_page(words, bboxes)
        return self._merge_bio_entities(tagged_words, page=page)
import os
import torch
from dotenv import load_dotenv
from transformers import AutoModelForTokenClassification, AutoTokenizer

# Load environment variables from local .env file
load_dotenv()
HF_TOKEN = os.getenv("HF_TOKEN")


class LiLTInference:
    """Runs LiLT token classification inference on OCR words and bounding boxes."""

    def __init__(self) -> None:
        """Load the tokenizer, fine-tuned model, and label mapping onto CPU/GPU."""
        self.model_id = "Satyamkarn100/findocai-lilt-fatura"
        self.device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
        self.max_chunk_tokens = 510  # 512 model limit minus CLS and SEP tokens

        self.tokenizer = AutoTokenizer.from_pretrained(self.model_id, token=HF_TOKEN)
        self.model = AutoModelForTokenClassification.from_pretrained(self.model_id, token=HF_TOKEN)
        self.model.to(self.device)
        self.model.eval()

        self.id2label = self.model.config.id2label

    def _prepare_chunks(
        self,
        words: list[str],
        bboxes: list[list[int]],
    ) -> list[tuple[list[int], list[list[int]], list[int | None]]]:
        """Tokenize words, align bounding boxes, and split into 510-token chunks."""
        # Clamp coordinates to LiLT's valid [0, 1000] range
        safe_bboxes = [[min(max(coord, 0), 1000) for coord in box] for box in bboxes]

        # Tokenize pre-split words without truncation or special tokens
        encoding = self.tokenizer(
            words,
            boxes=safe_bboxes,
            add_special_tokens=False,
            truncation=False,
        )

        input_ids = encoding["input_ids"]
        aligned_bboxes = encoding["bbox"]
        word_ids = encoding.word_ids()

        # Slice sequences into fixed-size chunks to stay within the 512-token limit
        chunks = []
        for i in range(0, len(input_ids), self.max_chunk_tokens):
            end = i + self.max_chunk_tokens
            chunks.append((input_ids[i:end], aligned_bboxes[i:end], word_ids[i:end]))

        return chunks

    def predict_page(
        self,
        words: list[str],
        bboxes: list[list[int]],
    ) -> list[tuple[str, str]]:
        """Predict one BIO tag per OCR word across all chunks of a page."""
        if not words:
            return []
        if len(words) != len(bboxes):
            raise ValueError("words and bboxes must have the same length.")

        chunks = self._prepare_chunks(words, bboxes)
        cls_id = self.tokenizer.cls_token_id
        sep_id = self.tokenizer.sep_token_id

        results: list[tuple[str, str]] = []
        prev_word_idx: int | None = None

        for chunk_ids, chunk_boxes, chunk_wids in chunks:
            # Frame chunk with CLS/SEP tokens and dummy [0, 0, 0, 0] boxes
            ids = [cls_id] + chunk_ids + [sep_id]
            boxes = [[0, 0, 0, 0]] + chunk_boxes + [[0, 0, 0, 0]]
            wids = [None] + chunk_wids + [None]
            attention_mask = [1] * len(ids)

            # Convert lists to batched PyTorch tensors (batch size = 1)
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

            # Pick the highest-scoring label ID for each token
            pred_ids = outputs.logits.argmax(dim=-1)[0].tolist()

            # Keep only the first subword prediction for each original word
            for pred_id, word_idx in zip(pred_ids, wids):
                if word_idx is None or word_idx == prev_word_idx:
                    continue
                results.append((words[word_idx], self.id2label[pred_id]))
                prev_word_idx = word_idx

        return results

    def _merge_bio_entities(
        self,
        tagged_words: list[tuple[str, str]],
    ) -> dict[str, list[str]]:
        """Merge consecutive BIO-tagged words into grouped entity strings."""
        entities: dict[str, list[str]] = {}
        current_label: str | None = None
        current_tokens: list[str] = []

        def flush() -> None:
            """Save the active entity span and reset state."""
            nonlocal current_label, current_tokens
            if current_label is not None and current_tokens:
                entities.setdefault(current_label, []).append(" ".join(current_tokens))
            current_label = None
            current_tokens = []

        for word, tag in tagged_words:
            if tag == "O":
                flush()
            elif tag.startswith("B-"):
                flush()
                current_label = tag[2:]
                current_tokens = [word]
            elif tag.startswith("I-"):
                label = tag[2:]
                if current_label == label:
                    current_tokens.append(word)
                else:
                    # Treat an orphan I- tag as the start of a new entity
                    flush()
                    current_label = label
                    current_tokens = [word]
            else:
                flush()

        # Save any remaining entity at the end of the page
        flush()
        return entities

    def extract_entities(
        self,
        words: list[str],
        bboxes: list[list[int]],
    ) -> dict[str, list[str]]:
        """Run full page inference and return merged entities."""
        tagged_words = self.predict_page(words, bboxes)
        return self._merge_bio_entities(tagged_words)
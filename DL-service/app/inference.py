import os
import torch
from dotenv import load_dotenv
from transformers import AutoModelForTokenClassification, AutoTokenizer

# Load environment variables (such as HF_TOKEN) from the local .env file
load_dotenv()

# Retrieve the Hugging Face access token from the runtime environment
HF_TOKEN = os.getenv("HF_TOKEN")


class LiLTInference:
    """Runs Layout-Independent Language Transformer (LiLT) inference on OCR outputs."""

    def __init__(self) -> None:
        """Initialize the compute device and load the pretrained tokenizer and model."""
        # Repository ID of the fine-tuned LiLT model on Hugging Face Hub
        self.model_id = "Satyamkarn100/findocai-lilt-fatura"

        # Select GPU (CUDA) if available; otherwise fall back to CPU
        self.device = torch.device("cuda" if torch.cuda.is_available() else "cpu")

        # Load the pretrained subword tokenizer for the target model
        self.tokenizer = AutoTokenizer.from_pretrained(self.model_id, token=HF_TOKEN)

        # TODO (Task 1): Complete model initialization below:
        # 1. Load self.model via AutoModelForTokenClassification.from_pretrained(...)
        # 2. Move self.model to self.device and switch to evaluation mode (.eval())
        # 3. Store the label mapping from self.model.config.id2label in self.id2label

        self.model= AutoModelForTokenClassification.from_pretrained(self.model_id,token=HF_TOKEN)
        self.model.to(self.device)
        self.model.eval()
        self.id2label = self.model.config.id2label

    def _prepare_chunks(self, words: list[str], bboxes: list[list[int]]):
        """Tokenize OCR words into subwords and align bounding boxes to each token."""
        # Convert pre-split words into subword token IDs without special tokens or truncation
        encoding = self.tokenizer(
            words,
            boxes = bboxes,
            add_special_tokens=False,
            truncation=False,
        )
    
        # Extract numeric token IDs and their mapping back to original word indices
        input_ids = encoding["input_ids"]
        aligned_bboxes = encoding["bbox"]
        word_ids = encoding.word_ids()

        return input_ids,aligned_bboxes,word_ids

    def predict_page(self,words:list[str],bboxes: list[list[int]]) -> list[tuple[str,str]]:

        if not words:
            return []

        input_ids,aligned_bboxes,word_ids = self._prepare_chunks(words,aligned_bboxes)

        cls_id = self.tokenizer.cls_token_id # 0
        sep_id = self.tokenizer.sep_token_id # 2

        ids = [cls_id] + input_ids + [sep_id] # [0,...... ,2]
        boxes = [[0,0,0,0]] + aligned_bboxes + [[0,0,0,0]]
        wids = [None] + word_ids + [None]

        attention_mask = [1] * len(ids)

        


        
        








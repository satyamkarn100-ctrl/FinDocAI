import torch
from transformers import AutoTokenizer,AutoModelForTokenClassification
from dotenv import load_dotenv
import os
load_dotenv()

HF_TOKEN = os.getenv("HF_TOKEN")

class LiLTInference:
    def __init__(self):
        self.model_id = "Satyamkarn100/findocai-lilt-fatura"
        self.device = torch.device("cuda" if torch.cuda.is_available() else "cpu")
        self.tokenizer= AutoTokenizer.from_pretrained(self.model_id,token=HF_TOKEN)
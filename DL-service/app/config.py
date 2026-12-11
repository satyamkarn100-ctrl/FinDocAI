from pathlib import Path
import os
from dotenv import load_dotenv

ENV_PATH  = Path(__file__).resolve().parent.parent / ".env"
load_dotenv(dotenv_path=ENV_PATH)

MODEL_ID = os.getenv("MODEL_ID")

if not MODEL_ID:
    raise ValueError("Model ID not found")

MAX_LENGTH = 512
STRIDE = 128

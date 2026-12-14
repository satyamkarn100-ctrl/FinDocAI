from pathlib import Path
from fastapi import HTTPException

ALLOWED_EXTENSIONS = {".pdf", ".png", ".jpg", ".jpeg"}
MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024  # 10 MB


def validate_upload(filename: str | None, file_bytes: bytes) -> bool:
    """Validate uploaded file type, size, and signature. Returns True if PDF."""
    if not filename:
        raise HTTPException(status_code=400, detail="Filename is missing.")

    # Check file extension
    ext = Path(filename).suffix.lower()
    if ext not in ALLOWED_EXTENSIONS:
        raise HTTPException(
            status_code=400,
            detail="Unsupported file type. Only PDF, PNG, JPG, and JPEG are allowed.",
        )

    # Check empty or oversized files
    if not file_bytes:
        raise HTTPException(status_code=400, detail="Uploaded file is empty.")

    if len(file_bytes) > MAX_FILE_SIZE_BYTES:
        raise HTTPException(status_code=413, detail="File size exceeds the 10 MB limit.")

    # Verify file header bytes so renamed fake files cannot crash OCR
    if ext == ".pdf":
        if not file_bytes.startswith(b"%PDF"):
            raise HTTPException(status_code=400, detail="Invalid PDF file.")
        return True

    if ext == ".png" and not file_bytes.startswith(b"\x89PNG\r\n\x1a\n"):
        raise HTTPException(status_code=400, detail="Invalid PNG image.")

    if ext in {".jpg", ".jpeg"} and not file_bytes.startswith(b"\xff\xd8\xff"):
        raise HTTPException(status_code=400, detail="Invalid JPEG image.")

    return False
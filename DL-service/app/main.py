from contextlib import asynccontextmanager
from fastapi import FastAPI, File, HTTPException, UploadFile

from app.inference import LiLTInference
from app.ocr import DocTROCR
from app.schemas import ExtractedEntity, ExtractionResponse
from app.validator import validate_upload
from app.parser import parse_invoice_fields


@asynccontextmanager
async def lifespan(app: FastAPI):
    """Load OCR and LiLT models once when the server starts."""
    app.state.ocr = DocTROCR()
    app.state.lilt = LiLTInference()
    yield


app = FastAPI(
    title="FinDocAI DL Service",
    version="1.0.0",
    lifespan=lifespan,
)


@app.get("/health")
def health_check() -> dict:
    """Verify the service is running and models are loaded."""
    return {
        "status": "ok",
        "ocr_loaded": hasattr(app.state, "ocr"),
        "lilt_loaded": hasattr(app.state, "lilt"),
    }


@app.post("/extract", response_model=ExtractionResponse)
def extract_invoice(file: UploadFile = File(...)) -> ExtractionResponse:
    """Run OCR and LiLT extraction on an uploaded PDF or image invoice."""
    file_bytes = file.file.read()
    is_pdf = validate_upload(file.filename, file_bytes)

    try:
        # Extract words and normalized [0, 1000] boxes for every page
        pages = app.state.ocr.extract_pages(file_bytes, is_pdf=is_pdf)

        all_fields: dict[str, list[ExtractedEntity]] = {}

        # Run LiLT on each page and combine extracted entities
        for page_index, page_data in enumerate(pages):
            page_entities = app.state.lilt.extract_entities(
                words=page_data["words"],
                bboxes=page_data["bboxes"],
                page=page_index,
            )

            for field_name, entity_list in page_entities.items():
                if field_name not in all_fields:
                    all_fields[field_name] = []
                all_fields[field_name].extend(entity_list)

        parsed_invoice = parse_invoice_fields(all_fields)
        return ExtractionResponse(
            filename=file.filename or "unknown",
            page_count=len(pages),
            parsed=parsed_invoice,
            fields=all_fields,
        )

    except HTTPException:
        raise
    except Exception as exc:
        raise HTTPException(status_code=500, detail=f"Extraction failed: {str(exc)}")
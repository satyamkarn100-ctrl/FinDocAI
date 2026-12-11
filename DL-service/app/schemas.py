from pydantic import BaseModel,Field


class ExtractedEntity(BaseModel):
    field : str
    text :str
    confidence:float
    bbox: list[int]
    page: int = 0


class ExtractionResponse(BaseModel):
    filename : str
    page_count:int
    fields: dict[str,list[ExtractedEntity]] = Field(default_factory=dict)

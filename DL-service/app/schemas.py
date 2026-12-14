from pydantic import BaseModel,Field


class ExtractedEntity(BaseModel):
    field : str
    text :str
    confidence:float
    bbox: list[int]
    page: int = 0


class ParsedInvoice(BaseModel):
    invoice_number: str | None= None
    invoice_date: str | None = None
    due_date:str | None = None
    seller_name:str | None = None
    seller_address: str | None = None
    customer_name: str | None = None
    sub_total: float | None = None
    tax: float | None = None
    total: float | None = None





class ExtractionResponse(BaseModel):
    filename : str
    page_count:int
    parsed: ParsedInvoice = Field(default_factory=ParsedInvoice)
    fields: dict[str,list[ExtractedEntity]] = Field(default_factory=dict)

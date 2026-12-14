import re
from app.schemas import ExtractedEntity, ParsedInvoice


def _pick_best_text(
    fields: dict[str, list[ExtractedEntity]],
    key: str,
    min_conf: float = 0.50,
) -> str | None:
    """Return the highest-confidence text for a field above min_conf."""
    items = fields.get(key)
    if not items:
        return None

    best_item = items[0]
    for item in items:
        if item.confidence > best_item.confidence:
            best_item = item

    if best_item.confidence < min_conf:
        return None
    return best_item.text.strip()


def _strip_label_prefix(text: str | None) -> str | None:
    """Remove prefixes like 'Date:' or 'Total:' and return None if nothing remains."""
    if not text:
        return None

    if ":" in text:
        # Keep only the value after the first colon
        text = text.split(":", 1)[1].strip()

    return text if text else None


def _parse_amount(text: str | None) -> float | None:
    """Extract a numeric float from money strings like 'Total: $1,450.00'."""
    cleaned = _strip_label_prefix(text)
    if not cleaned:
        return None

    match = re.search(r"\d[\d,]*\.?\d*", cleaned)
    if not match:
        return None

    number_str = match.group(0).replace(",", "")
    return float(number_str)


def parse_invoice_fields(fields: dict[str, list[ExtractedEntity]]) -> ParsedInvoice:
    """Convert raw BIO entities into clean, database-ready invoice fields."""
    return ParsedInvoice(
        invoice_number=_strip_label_prefix(_pick_best_text(fields, "NUMBER")),
        invoice_date=_strip_label_prefix(_pick_best_text(fields, "DATE")),
        due_date=_strip_label_prefix(_pick_best_text(fields, "DUE_DATE")),
        seller_name=_strip_label_prefix(_pick_best_text(fields, "SELLER_NAME")),
        seller_address=_pick_best_text(fields, "SELLER_ADDRESS"),
        customer_name=_strip_label_prefix(_pick_best_text(fields, "CUSTOMER")),
        sub_total=_parse_amount(_pick_best_text(fields, "SUB_TOTAL")),
        tax=_parse_amount(_pick_best_text(fields, "TAX")),
        total=_parse_amount(_pick_best_text(fields, "TOTAL")),
    )
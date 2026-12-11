from doctr.io import DocumentFile
from doctr.models import ocr_predictor

class DocTROCR:
    def __init__(self):
        self.predictor = ocr_predictor(
            det_arch="db_resnet50",
            reco_arch='crnn_vgg16_bn',
            pretrained=True,
            assume_straight_pages=True,
            straighten_pages=False,
            detect_orientation=False
        )

    def _normalize_box(self,geometry) -> list[int]:
        (xmin,ymin),(xmax,ymax) = geometry
        x0= max(0,min(1000,int(round(xmin * 1000))))
        y0 = max(0,min(1000,int(round(ymin * 1000))))
        x1 = max(0, min(1000, int(round(xmax * 1000))))
        y1 = max(0, min(1000, int(round(ymax * 1000))))

        x1 = max(x0,x1)
        y1 = max(y0,y1)
        return [x0,y0,x1,y1]

    def extract_pages(self,file_bytes:bytes,is_pdf:bool=False) -> list[dict]:

        if is_pdf:
            doc = DocumentFile.from_pdf(file_bytes)

        else:
            doc = DocumentFile.from_images(file_bytes)

        result = self.predictor(doc)

        pages_ouput = []
        for page in result.pages:
            words = []
            bboxes = []

            for block in page.blocks:
                for line in block.lines:
                    for word in line.words:
                        text = word.value.strip()
                        if not text:
                            continue

                        box = self._normalize_box(word.geometry)
                        words.append(text)
                        bboxes.append(box)

            pages_ouput.append({
                "words":words,
                'bboxes':bboxes,
            })
        return pages_ouput
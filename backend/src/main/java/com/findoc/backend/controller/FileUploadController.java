package com.findoc.backend.controller;

import com.findoc.backend.dto.FastApiResponseDto;
import com.findoc.backend.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
public class FileUploadController {

    private final InvoiceService invoiceService;

    public FileUploadController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @PostMapping("/files")
    public ResponseEntity<FastApiResponseDto> uploadFile(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        FastApiResponseDto result = invoiceService.processInvoice(file);
        return ResponseEntity.ok(result);
    }
}

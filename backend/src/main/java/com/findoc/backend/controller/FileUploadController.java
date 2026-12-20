package com.findoc.backend.controller;
import com.findoc.backend.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
public class FileUploadController {
    @PostMapping("/files")
    public ResponseEntity<String> upload(
            @RequestParam("file") MultipartFile file)
            throws IOException
    {


        if (file.isEmpty()) {

            return ResponseEntity.badRequest()
                    .body("File cannot be empty");
        } else {
            String contentType = file.getContentType();

            if (contentType == null) {
                return ResponseEntity.badRequest()
                        .body("File type cannot be determined");

            } else if (
                    contentType.equals("application/pdf") ||
                            contentType.equals("image/png") ||
                            contentType.equals("image/jpeg")
            ) {
//                return ResponseEntity.ok(
//                        "Received " + file.getSize() + " bytes"
                    String result = invoiceService.processInvoice(file);
                    return ResponseEntity.ok(result);


            } else {
                return ResponseEntity.badRequest()
                        .body("Only PDF, PNG and JPEG files are allowed");
            }
        }
    }
    private final InvoiceService invoiceService;

    public FileUploadController(InvoiceService invoiceService) {

        this.invoiceService = invoiceService;
    }

}


package com.findoc.backend.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class InvoiceService {
    public String processInvoice(MultipartFile file){
        return "Service ko File mil gai: " + file.getOriginalFilename();
    }
}

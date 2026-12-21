package com.findoc.backend.service;

import com.findoc.backend.dto.FastApiResponseDto;
import com.findoc.backend.entity.Invoice;
import com.findoc.backend.repository.InvoiceRepository;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;


@Service
public class InvoiceService {

    private final RestClient restClient;
    private final InvoiceRepository invoiceRepository;

    public InvoiceService(RestClient restClient, InvoiceRepository invoiceRepository){

        this.restClient = restClient;
        this.invoiceRepository = invoiceRepository;
    }




    public FastApiResponseDto processInvoice(MultipartFile file){
        MultiValueMap<String,Object> body = new LinkedMultiValueMap<>();
        body.add("file",file.getResource());
        FastApiResponseDto response =  restClient.post()
                .uri("/extract") // Yahan apne FastAPI ka exact route daal dena
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(FastApiResponseDto.class);

        if (response != null){
            Invoice invoice = new Invoice();
            invoice.setFilename(response.getFilename());
            invoice.setPageCount(response.getPageCount());

            if (response.getParsed() != null){
                var parsed = response.getParsed();
                invoice.setInvoiceNumber(parsed.getInvoiceNumber());
                invoice.setInvoiceDate(parsed.getInvoiceDate());
                invoice.setCustomerName(parsed.getCustomerName());
                invoice.setDueDate(parsed.getDueDate());
                invoice.setSellerName(parsed.getSellerName());
                invoice.setSellerAddress(parsed.getSellerAddress());
                invoice.setSubTotal(parsed.getSubTotal());
                invoice.setTax(parsed.getTax());
                invoice.setTotal(parsed.getTotal());


            }
            invoiceRepository.save(invoice);

        }

        return response;
    }
}

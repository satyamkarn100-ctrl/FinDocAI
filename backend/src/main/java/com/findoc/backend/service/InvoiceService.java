package com.findoc.backend.service;

import com.findoc.backend.dto.FastApiResponseDto;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;


@Service
public class InvoiceService {

    private final RestClient restClient;

    public InvoiceService(RestClient restClient){
        this.restClient = restClient;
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
        return response;
    }
}

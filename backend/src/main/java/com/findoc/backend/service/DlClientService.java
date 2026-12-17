package com.findoc.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class DlClientService {
    private final RestClient restClient;

    public DlClientService(
            RestClient.Builder restClientBuilder,
            @Value("${dl.service.url}") String dlServiceUrl
    ) {
        this.restClient = restClientBuilder.baseUrl(dlServiceUrl).build();
    }



}

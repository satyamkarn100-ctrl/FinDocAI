package com.findoc.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class RESTConfig {
    @Bean
    public RestClient restClient(@Value("${fastapi.url}") String fastApiUrl){
        return RestClient.builder().baseUrl(fastApiUrl).build();
    }
}

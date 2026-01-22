package com.example.demo.services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class InternalFileClient {

    @Value("${app.internal.host}")
    private String host;

    @Value("${app.internal.port}")
    private int port;

    private final RestTemplate restTemplate = new RestTemplate();

    public void save(String text) {
        String url = "http://" + host + ":" + port + "/internal/logs";
        restTemplate.postForEntity(url, text, Void.class);
    }
}

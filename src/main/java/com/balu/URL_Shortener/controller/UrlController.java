package com.balu.URL_Shortener.controller;

import com.balu.URL_Shortener.dto.CreateUrlRequest;
import com.balu.URL_Shortener.dto.UrlResponse;
import com.balu.URL_Shortener.service.UrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class UrlController {
    private final UrlService service;
    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping("/urls")
    public ResponseEntity<UrlResponse> urls(@Valid @RequestBody CreateUrlRequest request) {
        return ResponseEntity.
                status(HttpStatus.CREATED).
                body(service.createShortUrl(request));
    }
}

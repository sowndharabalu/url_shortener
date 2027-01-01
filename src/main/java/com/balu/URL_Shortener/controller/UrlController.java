package com.balu.URL_Shortener.controller;

import com.balu.URL_Shortener.dto.CreateUrlRequest;
import com.balu.URL_Shortener.dto.UrlResponse;
import com.balu.URL_Shortener.dto.UrlStatsResponse;
import com.balu.URL_Shortener.service.UrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/urls/")
public class UrlController {
    private final UrlService service;
    public UrlController(UrlService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<UrlResponse> createUrl(@Valid @RequestBody CreateUrlRequest request) {
        return ResponseEntity.
                status(HttpStatus.CREATED).
                body(service.createShortUrl(request));
    }

    @GetMapping("/{code}")
    public ResponseEntity<UrlStatsResponse> getUrls(@PathVariable String code) {
        return ResponseEntity.ok(service.getUrlDetails(code));
    }
}

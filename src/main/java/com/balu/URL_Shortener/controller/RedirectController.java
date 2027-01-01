package com.balu.URL_Shortener.controller;

import com.balu.URL_Shortener.service.RedirectService;
import com.balu.URL_Shortener.service.UrlService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedirectController {
    private final RedirectService service;
    public RedirectController(RedirectService service) {
        this.service = service;
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<String> shortCode(@PathVariable String shortCode) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.LOCATION,service.redirect(shortCode));
        headers.add(HttpHeaders.CACHE_CONTROL,"no-store");

        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .headers(headers).build();
    }
}

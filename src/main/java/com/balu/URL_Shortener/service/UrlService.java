package com.balu.URL_Shortener.service;

import com.balu.URL_Shortener.config.AppProperties;
import com.balu.URL_Shortener.config.ClockConfig;
import com.balu.URL_Shortener.config.ShortCodeGenerator;
import com.balu.URL_Shortener.dto.CreateUrlRequest;
import com.balu.URL_Shortener.dto.UrlResponse;
import com.balu.URL_Shortener.entity.ShortUrl;
import com.balu.URL_Shortener.exception.UrlNotFoundException;
import com.balu.URL_Shortener.repository.ShortUrlRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class UrlService {
    private final ShortCodeGenerator generator;
    private final ClockConfig clock;
    private final ShortUrlRepository repository;
    private final AppProperties appProp;

    public UrlService(ShortCodeGenerator generator,
                      ShortUrlRepository repository,
                      ClockConfig clock,
                      AppProperties appProp) {
        this.generator = generator;
        this.repository = repository;
        this.clock = clock;
        this.appProp = appProp;
    }

    public UrlResponse createShortUrl(CreateUrlRequest request) {
        String shortCode = generator.nextCode();
        Instant createdAt = clock.clock().instant();
        ShortUrl url = repository.save(
                new ShortUrl(
                        null,
                        shortCode,
                        request.originalUrl(),
                        createdAt,
                        request.expiresAt(),
                        null,
                        null
                ));

        String shortUrl=buildUrl(shortCode);

        return new UrlResponse(
                url.getShortCode(),
                shortUrl,
                url.getOriginalUrl(),
                url.getCreatedAt(),
                url.getExpiresAt()
        );
    }

    public String getOriginalUrl(String shortCode) {
        ShortUrl url = repository.findByShortCode(shortCode)
                .orElseThrow(()->new UrlNotFoundException("Url not found"));

        return url.getOriginalUrl();
    }

    private String buildUrl(String code) {
        String baseUrl = appProp.baseUrl();
        String normalizedUrl = baseUrl.endsWith("/") ? baseUrl.substring(0,baseUrl.length()-1) : baseUrl;
        return normalizedUrl + "/" +code;
    }
}

package com.balu.URL_Shortener.service;

import com.balu.URL_Shortener.config.AppProperties;
import com.balu.URL_Shortener.config.ClockConfig;
import com.balu.URL_Shortener.config.ShortCodeGenerator;
import com.balu.URL_Shortener.dto.CreateUrlRequest;
import com.balu.URL_Shortener.dto.UrlResponse;
import com.balu.URL_Shortener.dto.UrlStatsResponse;
import com.balu.URL_Shortener.entity.ShortUrl;
import com.balu.URL_Shortener.exception.BadRequestException;
import com.balu.URL_Shortener.exception.UrlNotFoundException;
import com.balu.URL_Shortener.mapper.ShortUrlMapper;
import com.balu.URL_Shortener.repository.ShortUrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class UrlService {
    private final ShortCodeGenerator generator;
    private final Clock clock;
    private final ShortUrlRepository repository;
    private final AppProperties appProp;
    private final ShortUrlMapper mapper;

    public UrlService(ShortCodeGenerator generator,
                      ShortUrlRepository repository,
                      Clock clock,
                      AppProperties appProp,
                      ShortUrlMapper mapper) {
        this.generator = generator;
        this.repository = repository;
        this.clock = clock;
        this.appProp = appProp;
        this.mapper = mapper;
    }

    @Transactional
    public UrlResponse createShortUrl(CreateUrlRequest request) {
        checkExpiry(request.expiresAt(), Instant.now(clock));

        String shortCode = generator.nextCode();
        Instant createdAt = clock.instant();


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

        return mapper.toResponse(url, appProp.baseUrl());
    }

    public UrlStatsResponse getUrlDetails(String shortCode) {
        ShortUrl url = repository.findByShortCode(shortCode)
                .orElseThrow(()->new UrlNotFoundException("Url not found"));

        return mapper.toStatusResponse(url, appProp.baseUrl(), Instant.now());
    }

    private void checkExpiry(Instant expiresAt,Instant now) {
        if(expiresAt == null) {
            return;
        }

        Instant minExpiry = now.plusSeconds(appProp.minExpirySeconds());
        if (expiresAt.isBefore(minExpiry)) {
            throw new BadRequestException("Invalid expiration time");
        }

        Instant maxExpiry = now.plus(Duration.ofDays(appProp.maxExpiryDays()));
        if (expiresAt.isAfter(maxExpiry)) {
            throw new BadRequestException("Invalid expiration time");
        }
    }
}

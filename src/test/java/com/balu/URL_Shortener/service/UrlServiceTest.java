package com.balu.URL_Shortener.service;

import com.balu.URL_Shortener.config.AppProperties;
import com.balu.URL_Shortener.config.ClockConfig;
import com.balu.URL_Shortener.config.ShortCodeGenerator;
import com.balu.URL_Shortener.dto.CreateUrlRequest;
import com.balu.URL_Shortener.dto.UrlResponse;
import com.balu.URL_Shortener.entity.ShortUrl;
import com.balu.URL_Shortener.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
public class UrlServiceTest {
    @Mock
    private ShortUrlRepository repository;
    @Mock
    private ShortCodeGenerator generator;
    @Mock
    private ClockConfig clockConfig;
    private AppProperties appProp;
    private UrlService service;

    private static final Instant NOW = Instant.parse("2026-12-30T15:30:00Z");
    private Clock clock;

    @BeforeEach
    public void setUp() {
        appProp = new AppProperties("http://localhost:8081");
        clock = Clock.fixed(NOW, ZoneOffset.UTC);

        when(clockConfig.clock()).thenReturn(clock);

        service = new UrlService(
                generator,
                repository,
                clockConfig,
                appProp
        );
    }


    @Test
    void createShortUrl_shouldSaveEntityAndReturnResponse() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                "dummy",
                Instant.parse("2027-01-01T00:00:00Z")
        );

        when(generator.nextCode()).thenReturn(shortCode);
        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UrlResponse response = service.createShortUrl(request);

        ArgumentCaptor<ShortUrl> entityCaptor = ArgumentCaptor.forClass(ShortUrl.class);
        verify(repository).save(entityCaptor.capture());

        ShortUrl saved = entityCaptor.getValue();
        assertEquals(shortCode, saved.getShortCode());
        assertEquals(originalUrl, saved.getOriginalUrl());
        assertEquals(NOW, saved.getCreatedAt());

        assertEquals(shortCode, response.shortCode());
        assertEquals(NOW, response.createdAt());
        assertEquals("http://localhost:8081/6LAze", response.shortUrl());
        assertEquals(originalUrl, response.originalUrl());
        assertEquals(Instant.parse("2027-01-01T00:00:00Z"), response.expiresAt());
    }
}

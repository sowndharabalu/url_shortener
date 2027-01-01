package com.balu.URL_Shortener.service;

import com.balu.URL_Shortener.config.AppProperties;
import com.balu.URL_Shortener.config.ShortCodeGenerator;
import com.balu.URL_Shortener.dto.CreateUrlRequest;
import com.balu.URL_Shortener.dto.UrlResponse;
import com.balu.URL_Shortener.entity.ShortUrl;
import com.balu.URL_Shortener.exception.BadRequestException;
import com.balu.URL_Shortener.mapper.ShortUrlMapper;
import com.balu.URL_Shortener.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Duration;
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
    private Clock fixedClock;
    private ShortUrlMapper mapper;
    private AppProperties appProp;
    private UrlService service;

    private static final Instant NOW = Instant.parse("2026-12-30T15:30:00Z");
    private static final long MIN_EXPIRY_TIME = 60L;
    private static final long MAX_EXPIRY_TIME = 365L;

    @BeforeEach
    public void setUp() {
        appProp = new AppProperties(
                "http://localhost:8081"
                ,MIN_EXPIRY_TIME
                ,MAX_EXPIRY_TIME
        );
        fixedClock = Clock.fixed(NOW, ZoneOffset.UTC);
        mapper = Mappers.getMapper(ShortUrlMapper.class);

        service = new UrlService(
                generator,
                repository,
                fixedClock,
                appProp,
                mapper
        );
    }


    @Test
    void createShortUrl_shouldSaveEntityAndReturnResponse() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                "dummy",
                Instant.parse("2027-04-01T00:00:00Z")
        );

        when(generator.nextCode()).thenReturn(shortCode);
        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(
                        invocation ->
                                invocation.getArgument(0)
                );

        UrlResponse response = service.createShortUrl(request);

        ArgumentCaptor<ShortUrl> captor = ArgumentCaptor
                .forClass(ShortUrl.class);
        verify(repository).save(captor.capture());

        ShortUrl saved = captor.getValue();
        assertEquals(shortCode, saved.getShortCode());
        assertEquals(originalUrl, saved.getOriginalUrl());
        assertEquals(NOW, saved.getCreatedAt());

        assertEquals(shortCode, response.shortCode());
        assertEquals(NOW, response.createdAt());
        assertEquals("http://localhost:8081/6LAze", response.shortUrl());
        assertEquals(originalUrl, response.originalUrl());
        assertEquals(Instant.parse("2027-04-01T00:00:00Z"), response.expiresAt());
    }

    @Test
    void createShortUrl_withExpiresAtIsNull_shouldNotThrowException() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                null,
                null
        );

        when(generator.nextCode()).thenReturn(shortCode);
        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(
                        invocation ->
                        invocation.getArgument(0)
                );

        UrlResponse response = service.createShortUrl(request);

        ArgumentCaptor<ShortUrl> captor = ArgumentCaptor.forClass(ShortUrl.class);
        verify(repository).save(captor.capture());

        assertNull(captor.getValue().getExpiresAt());
        assertNull(response.expiresAt());
        assertEquals(originalUrl, response.originalUrl());
    }

    @Test
    void createShortUrl_withExpiresInPast_shouldThrowBadRequest() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";
        Instant expiresAt = NOW.minusSeconds(10);

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                null,
                expiresAt
        );

        assertThrows(BadRequestException.class, () -> service.createShortUrl(request));
        verifyNoInteractions(generator, repository);
    }

    @Test
    void createShortUrl_withExpiresAt30SecAhead_shouldThrowBadRequest() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";
        Instant expiresAt = NOW.minusSeconds(30);

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                null,
                expiresAt
        );

        assertThrows(BadRequestException.class, () -> service.createShortUrl(request));
        verifyNoInteractions(generator, repository);
    }

    @Test
    void createShortUrl_withValidExpiresAt_shouldNotThrowException() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";
        Instant expiresAt = NOW.plus(Duration.ofDays(10));

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                null,
                expiresAt
        );

        when(generator.nextCode()).thenReturn(shortCode);
        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(
                invocation ->
                invocation.getArgument(0)
                );

        UrlResponse response = service.createShortUrl(request);

        ArgumentCaptor<ShortUrl> captor = ArgumentCaptor
                .forClass(ShortUrl.class);
        verify(repository).save(captor.capture());

        assertEquals(expiresAt, captor.getValue().getExpiresAt());
        assertEquals(expiresAt, response.expiresAt());
        assertEquals(NOW, captor.getValue().getCreatedAt());
    }

    @Test
    void createShortUrl_withExpiresAt2YearsAhead_shouldThrowBadRequest() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";
        Instant expiresAt = NOW.plus(Duration.ofDays(365*2));

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                null,
                expiresAt
        );

        assertThrows(BadRequestException.class, () -> service.createShortUrl(request));
        verifyNoInteractions(generator, repository);
    }

    @Test
    void createShortUrl_withExpiresAtExactlyAtMinimumBoundary_shouldSucceed() {
        String originalUrl = "https://spring.io";
        String shortCode = "6LAze";
        Instant expiresAt = NOW.plusSeconds(MIN_EXPIRY_TIME);

        CreateUrlRequest request = new CreateUrlRequest(
                originalUrl,
                null,
                expiresAt
        );

        when(generator.nextCode()).thenReturn(shortCode);
        when(repository.save(any(ShortUrl.class)))
                .thenAnswer(
                        invocation ->
                            invocation.getArgument(0)
                );

        UrlResponse response = service.createShortUrl(request);

        ArgumentCaptor<ShortUrl> captor = ArgumentCaptor
                .forClass(ShortUrl.class);
        verify(repository).save(captor.capture());

        assertEquals(expiresAt, captor.getValue().getExpiresAt());
        assertEquals(expiresAt, response.expiresAt());
    }
}

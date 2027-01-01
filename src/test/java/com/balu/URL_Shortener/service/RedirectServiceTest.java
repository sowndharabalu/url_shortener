package com.balu.URL_Shortener.service;

import com.balu.URL_Shortener.entity.ShortUrl;
import com.balu.URL_Shortener.exception.LinkExpiredException;
import com.balu.URL_Shortener.exception.UrlNotFoundException;
import com.balu.URL_Shortener.repository.ShortUrlRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RedirectServiceTest {
    @Mock
    private ShortUrlRepository repository;
    private Clock fixedClock;
    private RedirectService redirectService;

    private static final Instant NOW = Instant.parse("2027-01-01T10:00:00Z");

    @BeforeEach
    public void setUp() {
        fixedClock = Clock.fixed(NOW, ZoneOffset.UTC);
        redirectService = new RedirectService(repository, fixedClock);
    }

    @Test
    void redirect_activeLink_shouldReturnUrlAndIncrement(){
        String shortCode = "6LAze";
        String originalUrl = "https://google.com";

        ShortUrl activeUrl = createShortUrl(
                shortCode,
                originalUrl,
                NOW.minusSeconds(3600),
                NOW.plusSeconds(3600)
                );

        when(repository.findByShortCode(shortCode)).thenReturn(Optional.of(activeUrl));
        when(repository.updateClickCount(shortCode, NOW)).thenReturn(1);

        String url = redirectService.redirect(shortCode);

        assertEquals(originalUrl, url);
        verify(repository).updateClickCount(shortCode,NOW);
    }

    @Test
    void redirect_expiredLink_shouldThrow410AndNeverIncrement() {
        String shortCode = "6LAze";
        String originalUrl = "https://google.com";

        ShortUrl expiredUrl = createShortUrl(
                shortCode,
                originalUrl,
                NOW.minusSeconds(3600),
                NOW
        );

        when(repository.findByShortCode(shortCode)).thenReturn(Optional.of(expiredUrl));

        assertThrows(LinkExpiredException.class, () -> redirectService.redirect(shortCode));
        verify(repository, never()).updateClickCount(any(), any());
    }

    @Test
    void redirect_missingCode_shouldThrow404() {
        when(repository.findByShortCode("unknown")).thenReturn(Optional.empty());

        assertThrows(UrlNotFoundException.class, () -> redirectService.redirect("unknown"));
        verify(repository, never()).updateClickCount(any(), any());
    }

    @Test
    void redirect_whenIncrementReturnsZero_shouldThrow404() {
        String shortCode = "6LAze";
        String originalUrl = "https://google.com";

        ShortUrl activeUrl = createShortUrl(
                shortCode,
                originalUrl,
                NOW.minusSeconds(3600),
                NOW.plusSeconds(3600)
        );

        when(repository.findByShortCode(shortCode)).thenReturn(Optional.of(activeUrl));
        when(repository.updateClickCount(shortCode, NOW)).thenReturn(0);

        assertThrows(UrlNotFoundException.class, () -> redirectService.redirect(shortCode));
        verify(repository).updateClickCount(shortCode, NOW);
    }

    @Test
    void redirect_withNullExpiresAt_shouldNeverExpire() {
        String shortCode = "6LAze";
        String originalUrl = "https://google.com";

        ShortUrl permanentUrl = createShortUrl(
                shortCode,
                originalUrl,
                NOW.minusSeconds(86400 * 365L),
                null
        );

        when(repository.findByShortCode(shortCode)).thenReturn(Optional.of(permanentUrl));
        when(repository.updateClickCount(shortCode, NOW)).thenReturn(1);

        String url = redirectService.redirect(shortCode);

        assertEquals(originalUrl, url);
        verify(repository).updateClickCount(shortCode, NOW);
    }

    private ShortUrl createShortUrl(String shortCode,
                                    String originalUrl,
                                    Instant createdAt,
                                    Instant expiredAt) {
        return new ShortUrl(
                null,
                shortCode,
                originalUrl,
                createdAt,
                expiredAt,
                null,
                null
        );
    }
}

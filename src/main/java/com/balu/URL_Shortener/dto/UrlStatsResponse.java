package com.balu.URL_Shortener.dto;

import java.time.Instant;

public record UrlStatsResponse (
        String shortCode,
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant expiresAt,
        boolean expired,
        Long clickCount,
        Instant lastAccessedAt
){
}

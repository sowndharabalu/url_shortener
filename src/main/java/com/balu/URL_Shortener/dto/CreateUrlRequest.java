package com.balu.URL_Shortener.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;

public record CreateUrlRequest (
        @NotBlank
        String originalUrl,
        String customAlias,
        Instant expiresAt) {
}

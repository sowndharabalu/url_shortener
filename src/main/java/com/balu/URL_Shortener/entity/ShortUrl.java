package com.balu.URL_Shortener.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "short_urls")
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ShortUrl {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(name = "short_code", nullable = false, unique = true, length = 30)
    String shortCode;

    @Column(name = "original_url", nullable = false, length = 2048)
    String originalUrl;

    @Column(name = "created_at", nullable = false)
    Instant createdAt;

    @Column(name = "expires_at")
    Instant expiresAt;

    @Column(name = "last_accessed_at")
    Instant lastAccessedAt;

    @Column(name = "click_count", nullable = false)
    Long clickCount;

    @PrePersist
    void prePersist() {
        clickCount = clickCount == null ? 0L : clickCount;
    }
}

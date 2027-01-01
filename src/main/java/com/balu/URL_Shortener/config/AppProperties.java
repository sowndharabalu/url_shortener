package com.balu.URL_Shortener.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record AppProperties(
        String baseUrl,
        long minExpirySeconds,
        long maxExpiryDays
        ) {
}

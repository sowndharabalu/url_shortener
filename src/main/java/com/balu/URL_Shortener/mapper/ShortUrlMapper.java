package com.balu.URL_Shortener.mapper;

import com.balu.URL_Shortener.dto.UrlResponse;
import com.balu.URL_Shortener.dto.UrlStatsResponse;
import com.balu.URL_Shortener.entity.ShortUrl;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Instant;

@Mapper(componentModel = "spring")
public interface ShortUrlMapper {
    @Mapping(target = "shortUrl", expression = "java(buildShortUrl(baseUrl, entity.getShortCode()))")
    UrlResponse toResponse(ShortUrl entity, @Context String baseUrl);

    @Mapping(target = "shortUrl", expression = "java(buildShortUrl(baseUrl, entity.getShortCode()))")
    @Mapping(target = "expired", expression = "java(isExpired(entity.getExpiresAt(), now))")
    UrlStatsResponse toStatusResponse(ShortUrl entity, @Context String baseUrl, Instant now);

    default String buildShortUrl(String url, String shortCode) {
        String baseUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;

        return baseUrl + "/" + shortCode;
    }

    default boolean isExpired(Instant expiredAt, Instant now) {
        return expiredAt != null && !expiredAt.isAfter(now);
    }
}

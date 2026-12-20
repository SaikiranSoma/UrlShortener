package com.shortener.com.urlshortener.dto;

public record UrlStatsReponse(
        String originalUrl,

        String shortCode,

        Long clickCount,

        Long createdAt,

        Long expiresAt
) {
}

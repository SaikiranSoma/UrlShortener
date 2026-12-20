package com.shortener.com.urlshortener.dto;

public record UrlResponse(
        String originalUrl,

        String shortUrl,

        String shortCode,

        Long expiresAt

) {
}

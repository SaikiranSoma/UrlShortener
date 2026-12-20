package com.shortener.com.urlshortener.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UrlRequest(
        @NotBlank(message = "Original URL is required")
        @Size(max = 2048, message = "URL exceeds 2048 characters")
        String originalUrl,

        @Pattern(
                regexp = "^[a-zA-Z0-9_-]{3,30}$",
                message = "Alias must contain 3 to 30 valid characters"
        )
        String customAlias,

        @Min(value = 1, message = "Minimum expiration is 1 day")
        @Max(value = 365, message = "Maximum expiration is 365 days")
        Integer expirationDays

) {
}

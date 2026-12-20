package com.shortener.com.urlshortener.model;

import lombok.*;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
public class UrlMapping {

    private String shortCode;

    private String originalUrl;

    private Long createdAt;

    private Long expiresAt;

    private Long clickCount;

    @DynamoDbPartitionKey
    public String getShortCode() {
        return shortCode;
    }

    @DynamoDbAttribute("clickCount")
    public Long getClickCount() {
        return clickCount;
    }
}
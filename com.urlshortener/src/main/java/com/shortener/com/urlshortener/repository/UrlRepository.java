package com.shortener.com.urlshortener.repository;

import com.shortener.com.urlshortener.model.UrlMapping;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.Expression;
import software.amazon.awssdk.enhanced.dynamodb.Key;
import software.amazon.awssdk.enhanced.dynamodb.model.PutItemEnhancedRequest;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.ConditionalCheckFailedException;
import software.amazon.awssdk.services.dynamodb.model.UpdateItemRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;


import java.util.Map;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class UrlRepository {
    private final DynamoDbTable<UrlMapping> urlTable;
    private final DynamoDbClient dynamoDbClient;

    // save the url when not present in the table
    public boolean saveIfAbsent(UrlMapping urlMapping){
        Expression condition=Expression.builder()
                .expression("attribute_not_exists(shortcode)")
                .build();
        PutItemEnhancedRequest<UrlMapping> request=
                PutItemEnhancedRequest.builder(UrlMapping.class)
                        .item(urlMapping)
                        .conditionExpression(condition)
                        .build();

        try{
            urlTable.putItem(request);
            return true;
        }catch (ConditionalCheckFailedException exception){
            return false;
        }
    }


    // Retrieve URL using the partition key
    public Optional<UrlMapping> findByShortCode(String shortCode) {

        Key key = Key.builder()
                .partitionValue(shortCode)
                .build();

        UrlMapping urlMapping = urlTable.getItem(
                request -> request
                        .key(key)
                        .consistentRead(true)
        );

        return Optional.ofNullable(urlMapping);
    }



    // Atomically increment the click count
    public boolean incrementClickCount(String shortCode, long now) {

        Map<String, AttributeValue> key = Map.of(
                "shortCode",
                AttributeValue.builder()
                        .s(shortCode)
                        .build()
        );

        Map<String, AttributeValue> values = Map.of(
                ":increment",
                AttributeValue.builder().n("1").build(),

                ":now",
                AttributeValue.builder()
                        .n(String.valueOf(now))
                        .build()
        );

        UpdateItemRequest request = UpdateItemRequest.builder()
                .tableName(urlTable.tableName())
                .key(key)
                .updateExpression("ADD clickCount :increment")
                .conditionExpression(
                        "attribute_exists(shortCode) AND expiresAt > :now"
                )
                .expressionAttributeValues(values)
                .build();

        try {
            dynamoDbClient.updateItem(request);
            return true;
        } catch (ConditionalCheckFailedException exception) {
            return false;
        }
    }

}

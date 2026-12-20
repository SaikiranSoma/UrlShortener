package com.shortener.com.urlshortener.service;


import com.shortener.com.urlshortener.dto.UrlRequest;
import com.shortener.com.urlshortener.dto.UrlResponse;
import com.shortener.com.urlshortener.dto.UrlStatsReponse;
import com.shortener.com.urlshortener.exception.*;
import com.shortener.com.urlshortener.model.UrlMapping;
import com.shortener.com.urlshortener.repository.UrlRepository;
import com.shortener.com.urlshortener.util.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class UrlService {
    private final UrlRepository urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;

    private static final int MAX_ATTEMPTS=5;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.default-expiration-days}")
    private int defaultExpirationDays;

    public UrlResponse shortenUrl(UrlRequest request){
        validateUrl(request.originalUrl());
        Instant now=Instant.now();

        int expirationDays= request.expirationDays()!=null
                ? request.expirationDays() : defaultExpirationDays;

        long expiresAt=now
                .plus(expirationDays, ChronoUnit.DAYS)
                .getEpochSecond();

        boolean customAlias=request.customAlias()!=null;

        if(customAlias&&isReserved(request.customAlias())){
            throw new InvalidUrlException("This alias is reserved");
        }

        for(int attempt=0;attempt<MAX_ATTEMPTS;attempt++){
            String shortCode=customAlias
                    ? request.customAlias() : shortCodeGenerator.generate();

            UrlMapping urlMapping=UrlMapping.builder()
                    .shortCode(shortCode)
                    .originalUrl(request.originalUrl())
                    .createdAt(now.getEpochSecond())
                    .expiresAt(expiresAt)
                    .clickCount(0L)
                    .build();

            boolean saved= urlRepository.saveIfAbsent(urlMapping);


            if(saved){
                return new UrlResponse(
                        urlMapping.getOriginalUrl(),
                        baseUrl+ "/"+ shortCode,
                        shortCode,
                        expiresAt
                );
            }


            if(customAlias){
                throw new AliasAlreadyExistsException("Custom alias alreaady exists");
            }
        }

        throw new ShortCodeGenerationException(
                "Unable to generate a unique short code"
        );

    }


    // Retrive original url for redirection
    public String getOriginalUrl(String shortCode){
        UrlMapping urlMapping=findUrl(shortCode);
        System.out.println("Short code: " + shortCode);

        System.out.println("Expiration time: "
                + urlMapping.getExpiresAt());

        System.out.println("Current time: "
                + Instant.now().getEpochSecond());

        System.out.println("Click count: "
                + urlMapping.getClickCount());

        long now=Instant.now().getEpochSecond();

        if(urlMapping.getExpiresAt()<=now){
            throw new UrlExpiredException("URL has expired");
        }

        boolean updated=urlRepository.incrementClickCount(
                shortCode,
                now
        );

        if(!updated){
            throw new UrlExpiredException("Url has expired or is unavialable");
        }

        return urlMapping.getOriginalUrl();
    }


    public UrlStatsReponse getUrlStats(String shortCode){
        UrlMapping urlMapping=findUrl(shortCode);

        return new UrlStatsReponse(
                urlMapping.getOriginalUrl(),
                urlMapping.getShortCode(),
                urlMapping.getClickCount(),
                urlMapping.getCreatedAt(),
                urlMapping.getExpiresAt()
        );
    }


    // common database lookup

    private UrlMapping findUrl(String shortCode){
        return urlRepository.findByShortCode(shortCode)
                .orElseThrow(()->
                        new UrlNotFoundException(
                                "Short URL ot found"
                        )
                );
    }

    //validate original URL
    private void validateUrl(String originalUrl){
        try{
            URI uri=new URI(originalUrl);
            String scheme=uri.getScheme();

            if(uri.getHost()==null||
                    (!"http".equalsIgnoreCase(scheme)&&
                     !"https".equalsIgnoreCase(scheme))) {
                throw new InvalidUrlException(
                        "Only valid HTTP and HTTPS URLs are allowed"
                );
            }
        }catch (URISyntaxException exception){
                throw new InvalidUrlException("Invalid URL format");
        }
    }

    private boolean isReserved(String alias) {
        return "api".equalsIgnoreCase(alias)
            ||"error".equalsIgnoreCase(alias);
    }
}

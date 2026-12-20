package com.shortener.com.urlshortener.controller;


import com.shortener.com.urlshortener.dto.UrlRequest;
import com.shortener.com.urlshortener.dto.UrlResponse;
import com.shortener.com.urlshortener.dto.UrlStatsReponse;
import com.shortener.com.urlshortener.service.UrlService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = {
        "http://localhost:3000",
        "http://localhost:5173",
        "https://url-shortener-frontend-blue-nine.vercel.app"
})
public class UrlController {
    private final UrlService urlService;

    // create short url
    @PostMapping("/api/shorten")
    public ResponseEntity<UrlResponse> shortenUrl(@Valid @RequestBody UrlRequest urlRequest){
        UrlResponse response=urlService.shortenUrl(urlRequest);
        return  ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    //Redirect to original URL

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirectToOrigianlUrl(@PathVariable("shortCode") String shortCode){
        String originalUrl= urlService.getOriginalUrl(shortCode);

        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(URI.create(originalUrl))
                .build();
    }

    //Retrice url statistics
    @GetMapping("/api/stats/{shortCode}")
    public ResponseEntity<UrlStatsReponse> getUrlStats(@PathVariable("shortCode") String shortCode){
            UrlStatsReponse response=urlService.getUrlStats(shortCode);
            return ResponseEntity.ok(response);
    }

    @GetMapping("/api/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("URL Shortener is running");
    }
}

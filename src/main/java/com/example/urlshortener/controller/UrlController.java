package com.example.urlshortener.controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.service.UrlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class UrlController {

    private final UrlService urlService;

    // Injected from application.properties (app.base-url=http://localhost:8080)
    @Value("${app.base-url}")
    private String baseUrl;

    @Autowired
    public UrlController(UrlService urlService) {
        this.urlService = urlService;
    }

    @PostMapping("/api/shorten")
    public ResponseEntity<?> shortenUrl(@RequestBody ShortenRequest request) {
        String originalUrl = request.getUrl();

        if (originalUrl == null || originalUrl.isBlank()) {
            return ResponseEntity.badRequest().body(errorBody("url is required"));
        }

        if (!isValidUrl(originalUrl)) {
            return ResponseEntity.badRequest().body(errorBody("url is not a valid URL"));
        }

        UrlMapping mapping = urlService.createShortUrl(originalUrl);
        String shortUrl = baseUrl + "/" + mapping.getShortCode();

        ShortenResponse response = new ShortenResponse(shortUrl, mapping.getShortCode(), mapping.getOriginalUrl());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/api/stats/{code}")
    public ResponseEntity<?> stats(@PathVariable String code) {
        Optional<UrlMapping> mapping = urlService.getByShortCode(code);

        if (mapping.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        UrlMapping url = mapping.get();
        return ResponseEntity.ok(Map.of(
                "shortCode", url.getShortCode(),
                "originalUrl", url.getOriginalUrl(),
                "clickCount", url.getClickCount(),
                "createdAt", url.getCreatedAt()
        ));
//        urlService.registerClick(mapping.get());

//        HttpHeaders headers = new HttpHeaders();
//        headers.setLocation(URI.create(mapping.get().getOriginalUrl()));
//        return ResponseEntity.status(HttpStatus.FOUND).headers(headers).build(); // 302 redirect
    }
    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        Optional<UrlMapping> mapping = urlService.getByShortCode(code);

        if (mapping.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        urlService.registerClick(mapping.get());

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(mapping.get().getOriginalUrl()));
        return ResponseEntity.status(HttpStatus.FOUND).headers(headers).build(); // 302 redirect
    }

    // Basic sanity check that the string is actually a well-formed URL
    private boolean isValidUrl(String value) {
        try {
            URL url = new URL(value);
            return url.getProtocol().equals("http") || url.getProtocol().equals("https");
        } catch (MalformedURLException e) {
            return false;
        }
    }

    private java.util.Map<String, String> errorBody(String message) {
        return java.util.Map.of("error", message);
    }
}

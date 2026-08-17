package com.example.urlshortener.service;

import com.example.urlshortener.model.UrlMapping;
import com.example.urlshortener.repository.UrlRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Optional;

@Service
public class UrlService {

    private static final String ALLOWED_CHARS =
            "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int CODE_LENGTH = 6;

    private final SecureRandom random = new SecureRandom();

    private final UrlRepository urlRepository;

    // Constructor injection - Spring automatically passes in the repository bean.
    @Autowired
    public UrlService(UrlRepository urlRepository) {
        this.urlRepository = urlRepository;
    }

    public UrlMapping createShortUrl(String originalUrl) {
        // If this URL was already shortened before, just return the existing mapping
        // instead of creating a duplicate entry.
        Optional<UrlMapping> existing = urlRepository.findByOriginalUrl(originalUrl);
        if (existing.isPresent()) {
            return existing.get();
        }

        String shortCode = generateUniqueCode();
        UrlMapping mapping = new UrlMapping(originalUrl, shortCode);
        return urlRepository.save(mapping);
    }

    public Optional<UrlMapping> getByShortCode(String shortCode) {
        return urlRepository.findByShortCode(shortCode);
    }

    // Called when a short link is actually visited, to track usage.
    public void registerClick(UrlMapping mapping) {
        mapping.setClickCount(mapping.getClickCount() + 1);
        urlRepository.save(mapping);
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = randomCode();
        } while (urlRepository.existsByShortCode(code)); // keep retrying on collision
        return code;
    }

    private String randomCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(ALLOWED_CHARS.charAt(random.nextInt(ALLOWED_CHARS.length())));
        }
        return sb.toString();
    }
}

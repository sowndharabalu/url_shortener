package com.balu.URL_Shortener.service;

import com.balu.URL_Shortener.entity.ShortUrl;
import com.balu.URL_Shortener.exception.LinkExpiredException;
import com.balu.URL_Shortener.exception.UrlNotFoundException;
import com.balu.URL_Shortener.repository.ShortUrlRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
public class RedirectService {
    private final ShortUrlRepository repository;
    private final Clock clock;
    public RedirectService(ShortUrlRepository repository,
                           Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Transactional
    public String redirect(String code) {
        ShortUrl shortUrl = repository.findByShortCode(code)
                .orElseThrow(()->new UrlNotFoundException("Url not found"));

        Instant now = Instant.now(clock);
        Instant expiresAt = shortUrl.getExpiresAt();

        if(expiresAt!=null && !expiresAt.isAfter(now)) {
            throw new LinkExpiredException("The current link has expired");
        }

        int rows = repository.updateClickCount(shortUrl.getShortCode(), now);
        if (rows == 0) {
            throw new UrlNotFoundException("Url not found");
        }

        return shortUrl.getOriginalUrl();
    }
}

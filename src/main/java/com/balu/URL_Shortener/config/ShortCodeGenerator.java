package com.balu.URL_Shortener.config;

import com.balu.URL_Shortener.repository.ShortUrlRepository;
import com.balu.URL_Shortener.util.Base62;
import org.springframework.stereotype.Component;

@Component
public class ShortCodeGenerator {
    private final ShortUrlRepository repo;

    public ShortCodeGenerator(ShortUrlRepository repo) {
        this.repo = repo;
    }

    public String nextCode(){
        Long nextNumber = repo.getNextShortCodeSequence();

        if (nextNumber == null) {
            throw new IllegalStateException("Sequence short_code_seq returned null");
        }

        return Base62.encode(nextNumber);
    }
}

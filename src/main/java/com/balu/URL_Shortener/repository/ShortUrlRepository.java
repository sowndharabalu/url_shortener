package com.balu.URL_Shortener.repository;

import com.balu.URL_Shortener.entity.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {
    Optional<ShortUrl> findByShortCode(String shortCode);

    @Query(value = "SELECT nextval('short_code_seq')", nativeQuery = true)
    Long getNextShortCodeSequence();

    @Modifying
    @Query( """
UPDATE ShortUrl s
SET s.clickCount = s.clickCount+1, lastAccessedAt = :now
WHERE s.shortCode = :code
""")
    int updateClickCount(@Param("code") String code, @Param("now") Instant now);
}

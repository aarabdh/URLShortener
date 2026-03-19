package org.aarabdh.urlshortener.sql;

import org.aarabdh.urlshortener.sql.domain.URL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public interface URLDao extends JpaRepository<URL, Long> {
    Optional<URL> findByShortCode(String shortCode);

    Optional<URL> findByOriginalUrl(String originalUrl);

    @Modifying
    @Transactional
    @Query("UPDATE URL u SET u.clickCount = u.clickCount + 1 WHERE u.id = :id")
    void incrementClickCount(@Param("id") Long id);
}

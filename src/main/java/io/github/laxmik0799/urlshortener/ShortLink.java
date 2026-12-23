package io.github.laxmik0799.urlshortener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/** One stored link. Its short code is the id in Base62, so it needs no column. */
@Entity
public class ShortLink {

    static final int MAX_URL_LENGTH = 2048;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false, length = MAX_URL_LENGTH)
    private String originalUrl;

    protected ShortLink() {
        // required by JPA
    }

    ShortLink(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }
}

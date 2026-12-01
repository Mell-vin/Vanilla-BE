package za.co.turacomarket.catalog.internal;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Read only for now. */
@Entity
@Table(name = "review")
public class Review {

    @Id
    private UUID id;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "author_name", nullable = false)
    private String authorName;

    @Column(nullable = false)
    private short rating;

    @Column(nullable = false)
    private String body;

    @Column(name = "verified_buyer", nullable = false)
    private boolean verifiedBuyer;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Review() {
        // For JPA.
    }

    public UUID getId() {
        return id;
    }

    public String getAuthorName() {
        return authorName;
    }

    public short getRating() {
        return rating;
    }

    public String getBody() {
        return body;
    }

    public boolean isVerifiedBuyer() {
        return verifiedBuyer;
    }
}

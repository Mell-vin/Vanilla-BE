package za.co.turacomarket.stores.internal;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Proof of who accepted which version of the seller terms, and when. Never changed. */
@Entity
@Table(name = "seller_agreement")
public class SellerAgreement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "terms_version", nullable = false, updatable = false)
    private String termsVersion;

    @Column(name = "accepted_terms", nullable = false, updatable = false)
    private String acceptedTerms;

    @Column(name = "agreed_at", nullable = false, updatable = false)
    private Instant agreedAt;

    protected SellerAgreement() {
        // For JPA.
    }

    SellerAgreement(UUID userId, String termsVersion, String acceptedTerms, Instant agreedAt) {
        this.userId = userId;
        this.termsVersion = termsVersion;
        this.acceptedTerms = acceptedTerms;
        this.agreedAt = agreedAt;
    }

    public Instant getAgreedAt() {
        return agreedAt;
    }
}

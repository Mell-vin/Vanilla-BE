package za.co.turacomarket.shopping.internal;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import za.co.turacomarket.catalog.ItemRef;

@Entity
@Table(name = "wishlist_item")
class WishlistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "option_label", nullable = false, updatable = false)
    private String optionLabel;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    protected WishlistItem() {
        // For JPA.
    }

    WishlistItem(UUID userId, ItemRef ref, Instant addedAt) {
        this.userId = userId;
        this.productId = ref.productId();
        this.optionLabel = ref.option();
        this.addedAt = addedAt;
    }

    ItemRef ref() {
        return new ItemRef(productId, optionLabel);
    }
}

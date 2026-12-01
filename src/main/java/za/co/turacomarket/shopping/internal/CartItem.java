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
@Table(name = "cart_item")
class CartItem {

    static final int MAX_QUANTITY = 99;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false, updatable = false)
    private UUID userId;

    @Column(name = "product_id", nullable = false, updatable = false)
    private UUID productId;

    @Column(name = "option_label", nullable = false, updatable = false)
    private String optionLabel;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "added_at", nullable = false, updatable = false)
    private Instant addedAt;

    protected CartItem() {
        // For JPA.
    }

    CartItem(UUID userId, ItemRef ref, int quantity, Instant addedAt) {
        this.userId = userId;
        this.productId = ref.productId();
        this.optionLabel = ref.option();
        this.addedAt = addedAt;
        change(quantity);
    }

    void change(int newQuantity) {
        quantity = Math.max(1, Math.min(newQuantity, MAX_QUANTITY));
    }

    ItemRef ref() {
        return new ItemRef(productId, optionLabel);
    }

    int getQuantity() {
        return quantity;
    }
}

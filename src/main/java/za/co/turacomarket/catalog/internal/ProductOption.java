package za.co.turacomarket.catalog.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** A size, colour or pack, with its own price. A special follows the product's end date. */
@Embeddable
public record ProductOption(
        @Column(nullable = false) @NotBlank @Size(max = 60) String label,
        @Column(name = "price_cents", nullable = false) @Positive @Max(ProductDetails.MAX_PRICE_CENTS) long priceCents,
        @Column(name = "special_price_cents") @Positive Long specialPriceCents) {
}

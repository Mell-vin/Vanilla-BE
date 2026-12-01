package za.co.turacomarket.catalog;

import java.util.UUID;

/** Points at a product and one of its options (empty when it has none). */
public record ItemRef(UUID productId, String option) {
}

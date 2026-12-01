package za.co.turacomarket.stores;

import java.util.UUID;

/** What other modules need to know about a store. */
public record StoreSummary(UUID id, String slug, String name, boolean foodCertificateVerified,
        /** True when buyers may see the store. */
        boolean visible,
        /** Orders of at least this much are delivered free; null when there is no such offer. */
        Long freeDeliveryOverCents) {
}

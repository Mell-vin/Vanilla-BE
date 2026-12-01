package za.co.turacomarket.stores;

import java.util.UUID;

/** What other modules need to know about a store. */
public record StoreSummary(UUID id, String slug, String name, boolean foodCertificateVerified) {
}

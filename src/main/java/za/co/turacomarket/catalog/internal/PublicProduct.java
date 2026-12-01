package za.co.turacomarket.catalog.internal;

import java.util.List;
import java.util.UUID;

/**
 * A product as buyers see it. Prices include the platform fee; the seller's own price
 * and exact stock are not sent. {@code wasCents} is set only while a special runs.
 */
record PublicProduct(String slug, String storeSlug, String storeName, UUID categoryId, String name,
        String description, String inTheBox, String ingredients, String optionName, List<Option> options,
        long priceCents, Long wasCents, boolean foodCertificateVerified, boolean inStock) {

    record Option(String label, long priceCents, Long wasCents) {
    }
}

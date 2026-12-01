package za.co.turacomarket.catalog.internal;

import java.util.List;
import java.util.UUID;

/**
 * A product as buyers see it. Prices include the platform fee; the seller's own price
 * and exact stock are not sent. {@code wasCents} is set only while a special runs.
 * Reviews are filled in only when a single product is asked for.
 */
record PublicProduct(String slug, String storeSlug, String storeName, String categorySlug, String categoryName,
        String subcategorySlug, String name, String description, String inTheBox, String ingredients,
        String optionName, List<Option> options, long priceCents, Long wasCents, boolean food,
        boolean foodCertificateVerified, boolean inStock, List<UUID> imageIds, List<PublicReview> reviews) {

    record Option(String label, long priceCents, Long wasCents) {
    }

    record PublicReview(UUID id, String author, int rating, String text, boolean verifiedBuyer) {
    }

    PublicProduct withReviews(List<PublicReview> found) {
        return new PublicProduct(slug, storeSlug, storeName, categorySlug, categoryName, subcategorySlug, name,
                description, inTheBox, ingredients, optionName, options, priceCents, wasCents, food,
                foodCertificateVerified, inStock, imageIds, found);
    }
}

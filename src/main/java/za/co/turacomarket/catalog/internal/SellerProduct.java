package za.co.turacomarket.catalog.internal;

import java.util.List;
import java.util.UUID;

/** A product as its seller sees it, beside what buyers will pay. */
record SellerProduct(UUID id, String slug, ProductDetails details, long buyerPriceCents,
        Long buyerSpecialPriceCents, List<UUID> imageIds) {
}

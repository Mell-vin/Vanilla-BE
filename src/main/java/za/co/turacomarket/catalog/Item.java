package za.co.turacomarket.catalog;

import java.util.UUID;

/**
 * One thing that can be bought: a product, in one of its options.
 *
 * @param option          empty when the product has no options
 * @param priceCents      what the buyer pays today, fee included
 * @param sellerPriceCents the seller's own price today
 * @param available       false when buyers may not buy it now, whatever the stock
 */
public record Item(UUID productId, String option, UUID storeId, String storeSlug, String storeName,
        Long freeDeliveryOverCents, String productSlug, String name, String categorySlug, UUID imageId,
        long priceCents, long sellerPriceCents, int stock, boolean available) {
}

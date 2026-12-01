package za.co.turacomarket.shopping.internal;

import java.util.List;
import java.util.UUID;

import za.co.turacomarket.catalog.Item;
import za.co.turacomarket.shopping.Basket;

/** A buyer's cart and wishlist, as the website shows them. */
record ShoppingView(Cart cart, List<Entry> wishlist) {

    record Cart(List<Parcel> parcels, long itemsCents, long deliveryCents, long totalCents) {
    }

    record Parcel(String storeSlug, String storeName, List<Entry> lines, long itemsCents, long deliveryCents) {
    }

    /** @param quantity 0 for a wishlist entry */
    record Entry(String storeSlug, String storeName, String productSlug, String name, String categorySlug,
            String option, UUID imageId, long unitCents, int quantity, boolean available, String problem) {

        static Entry of(Item item, int quantity, String problem) {
            return new Entry(item.storeSlug(), item.storeName(), item.productSlug(), item.name(),
                    item.categorySlug(), item.option(), item.imageId(), item.priceCents(), quantity,
                    item.available(), problem);
        }
    }

    static Cart cart(Basket basket) {
        return new Cart(basket.parcels().stream()
                .map(p -> new Parcel(p.storeSlug(), p.storeName(),
                        p.lines().stream().map(l -> Entry.of(l.item(), l.quantity(), l.problem())).toList(),
                        p.itemsCents(), p.deliveryCents()))
                .toList(),
                basket.itemsCents(), basket.deliveryCents(), basket.totalCents());
    }
}

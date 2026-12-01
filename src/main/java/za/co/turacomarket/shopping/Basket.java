package za.co.turacomarket.shopping;

import java.util.List;
import java.util.UUID;

import za.co.turacomarket.catalog.Item;

/** A cart priced as it stands now: one parcel and one delivery fee for each seller. */
public record Basket(List<Parcel> parcels, long itemsCents, long deliveryCents) {

    /**
     * @param deliveryCents      what the buyer pays for delivery
     * @param sellerDeliveryCents what the seller pays when the delivery is free to the buyer
     */
    public record Parcel(UUID storeId, String storeSlug, String storeName, List<Line> lines, long itemsCents,
            long deliveryCents, long sellerDeliveryCents) {
    }

    /** @param problem why this line cannot be bought as it is, or null */
    public record Line(Item item, int quantity, String problem) {
    }

    public long totalCents() {
        return itemsCents + deliveryCents;
    }

    public List<Line> lines() {
        return parcels.stream().flatMap(p -> p.lines().stream()).toList();
    }
}

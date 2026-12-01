package za.co.turacomarket.shopping;

/** The delivery rule for one seller's parcel. */
public final class DeliveryFees {

    private DeliveryFees() {
    }

    /** True when the seller delivers this order free, and so pays the courier. */
    public static boolean free(long itemsCents, Long freeOverCents) {
        return freeOverCents != null && itemsCents >= freeOverCents;
    }
}

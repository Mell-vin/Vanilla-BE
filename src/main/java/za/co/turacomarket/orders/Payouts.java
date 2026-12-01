package za.co.turacomarket.orders;

/** What a seller is paid for a parcel. */
public final class Payouts {

    private Payouts() {
    }

    /** The seller's prices, less the courier fee when they offered free delivery. Never below zero. */
    public static long cents(long sellerItemsCents, long sellerDeliveryCents) {
        return Math.max(0, sellerItemsCents - sellerDeliveryCents);
    }
}

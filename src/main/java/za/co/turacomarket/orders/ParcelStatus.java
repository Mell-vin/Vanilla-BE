package za.co.turacomarket.orders;

import java.util.Set;

/**
 * Where one seller's parcel is. The buyer's money is held from TO_PACK until the
 * parcel is COMPLETED (released to the seller) or REFUNDED or CANCELLED (returned).
 */
public enum ParcelStatus {

    AWAITING_PAYMENT,
    TO_PACK,
    READY,
    IN_TRANSIT,
    DELIVERED,
    DISPUTED,
    COMPLETED,
    REFUNDED,
    CANCELLED;

    /** The statuses a parcel may move to from this one. */
    public Set<ParcelStatus> next() {
        return switch (this) {
            case AWAITING_PAYMENT -> Set.of(TO_PACK, CANCELLED);
            case TO_PACK -> Set.of(READY, CANCELLED);
            case READY -> Set.of(IN_TRANSIT, CANCELLED);
            case IN_TRANSIT -> Set.of(DELIVERED, COMPLETED, DISPUTED);
            case DELIVERED -> Set.of(COMPLETED, DISPUTED);
            case DISPUTED -> Set.of(COMPLETED, REFUNDED);
            case COMPLETED, REFUNDED, CANCELLED -> Set.of();
        };
    }

    public boolean canBecome(ParcelStatus target) {
        return next().contains(target);
    }
}

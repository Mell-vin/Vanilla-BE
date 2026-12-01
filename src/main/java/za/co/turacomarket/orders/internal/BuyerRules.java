package za.co.turacomarket.orders.internal;

import za.co.turacomarket.orders.ParcelStatus;

final class BuyerRules {

    private BuyerRules() {
    }

    /**
     * A buyer can confirm receipt once the parcel is on its way. A disputed parcel is
     * settled by our team instead.
     */
    static boolean canConfirm(ParcelStatus status) {
        return status == ParcelStatus.IN_TRANSIT || status == ParcelStatus.DELIVERED;
    }
}

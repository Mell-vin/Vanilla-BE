package za.co.turacomarket.orders;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ParcelStatusTest {

    @Test
    void moneyCannotBeReleasedBeforeTheParcelIsOnItsWay() {
        assertFalse(ParcelStatus.AWAITING_PAYMENT.canBecome(ParcelStatus.COMPLETED));
        assertFalse(ParcelStatus.TO_PACK.canBecome(ParcelStatus.COMPLETED));
        assertFalse(ParcelStatus.READY.canBecome(ParcelStatus.COMPLETED));
        assertTrue(ParcelStatus.DELIVERED.canBecome(ParcelStatus.COMPLETED));
    }

    @Test
    void aSentParcelCannotBeCancelled() {
        assertTrue(ParcelStatus.READY.canBecome(ParcelStatus.CANCELLED));
        assertFalse(ParcelStatus.IN_TRANSIT.canBecome(ParcelStatus.CANCELLED));
        assertFalse(ParcelStatus.DELIVERED.canBecome(ParcelStatus.CANCELLED));
    }

    @Test
    void finishedParcelsStayFinished() {
        assertTrue(ParcelStatus.COMPLETED.next().isEmpty());
        assertTrue(ParcelStatus.REFUNDED.next().isEmpty());
        assertTrue(ParcelStatus.CANCELLED.next().isEmpty());
    }
}

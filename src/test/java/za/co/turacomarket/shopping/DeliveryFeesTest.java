package za.co.turacomarket.shopping;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DeliveryFeesTest {

    @Test
    void deliveryIsFreeFromTheSellersMinimum() {
        assertFalse(DeliveryFees.free(49_999, 50_000L));
        assertTrue(DeliveryFees.free(50_000, 50_000L));
        assertFalse(DeliveryFees.free(1_000_000, null));
    }
}

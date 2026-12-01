package za.co.turacomarket.orders;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PayoutsTest {

    @Test
    void freeDeliveryComesOutOfTheSellersShare() {
        assertEquals(50_000, Payouts.cents(50_000, 0));
        assertEquals(40_100, Payouts.cents(50_000, 9_900));
        assertEquals(0, Payouts.cents(5_000, 9_900));
    }
}

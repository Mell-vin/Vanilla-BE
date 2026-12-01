package za.co.turacomarket.pricing;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import za.co.turacomarket.pricing.CommissionCalculator.Band;

class CommissionCalculatorTest {

    private final CommissionCalculator calculator = new CommissionCalculator(List.of(
            new Band(20_000L, 1800), new Band(50_000L, 1500), new Band(200_000L, 1200), new Band(null, 1000)));

    @Test
    void addsTheSlidingFeeOnTopOfTheSellerPrice() {
        long[][] examples = {
            {5_000, 5_900}, {6_000, 7_080}, {8_500, 10_030}, {10_000, 11_800},
            {25_000, 29_350}, {150_000, 170_100},
        };
        for (long[] example : examples) {
            assertEquals(example[1], calculator.buyerPriceCents(example[0]), "seller price " + example[0]);
        }
        assertEquals(56_100, calculator.feeCents(500_000));
    }

    @Test
    void aHigherPriceNeverCostsTheBuyerLess() {
        for (long edge : new long[] {20_000, 50_000, 200_000}) {
            assertTrue(calculator.buyerPriceCents(edge + 1) >= calculator.buyerPriceCents(edge));
            assertTrue(calculator.buyerPriceCents(edge) >= calculator.buyerPriceCents(edge - 1));
        }
    }

    @Test
    void refusesBadBandsAndPrices() {
        assertThrows(IllegalArgumentException.class, () -> new CommissionCalculator(List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> new CommissionCalculator(List.of(new Band(100L, 1000))));
        assertThrows(IllegalArgumentException.class, () -> new CommissionCalculator(
                List.of(new Band(200L, 1000), new Band(100L, 900), new Band(null, 800))));
        assertThrows(IllegalArgumentException.class, () -> calculator.feeCents(-1));
    }
}

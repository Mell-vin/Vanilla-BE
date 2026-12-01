package za.co.turacomarket.catalog;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class PricesTest {

    @Test
    void aSpecialRunsThroughItsEndDate() {
        LocalDate end = LocalDate.of(2026, 12, 24);
        assertTrue(Prices.specialRuns(100L, end, end));
        assertFalse(Prices.specialRuns(100L, end, end.plusDays(1)));
        assertFalse(Prices.specialRuns(null, end, end));
    }
}

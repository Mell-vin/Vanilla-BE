package za.co.turacomarket.catalog;

import java.time.LocalDate;

public final class Prices {

    private Prices() {
    }

    /** A special runs up to and including its end date. */
    public static boolean specialRuns(Long specialCents, LocalDate endsOn, LocalDate today) {
        return specialCents != null && endsOn != null && !today.isAfter(endsOn);
    }
}

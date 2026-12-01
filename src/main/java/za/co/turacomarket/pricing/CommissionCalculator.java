package za.co.turacomarket.pricing;

import java.util.List;

/**
 * Sliding fee: each rate applies only to the slice of the item price inside its band,
 * so a higher seller price never gives a lower buyer price. Whole cents throughout,
 * rounding half up once at the end.
 */
public final class CommissionCalculator {

    /**
     * @param upToCents upper edge of the slice, or null for "everything above"
     * @param rateBasisPoints 1800 is 18%
     */
    public record Band(Long upToCents, int rateBasisPoints) {
    }

    private final List<Band> bands;

    public CommissionCalculator(List<Band> bands) {
        if (bands == null || bands.isEmpty()) {
            throw new IllegalArgumentException("At least one fee band is needed.");
        }
        long previous = 0;
        for (int i = 0; i < bands.size(); i++) {
            Band band = bands.get(i);
            if (band.rateBasisPoints() < 0 || band.rateBasisPoints() > 10_000) {
                throw new IllegalArgumentException("A fee rate must be between 0% and 100%.");
            }
            boolean last = i == bands.size() - 1;
            if (last != (band.upToCents() == null)) {
                throw new IllegalArgumentException("Only the last fee band has no upper edge.");
            }
            if (!last) {
                if (band.upToCents() <= previous) {
                    throw new IllegalArgumentException("Fee band edges must increase.");
                }
                previous = band.upToCents();
            }
        }
        this.bands = List.copyOf(bands);
    }

    public List<Band> bands() {
        return bands;
    }

    public long feeCents(long sellerPriceCents) {
        if (sellerPriceCents < 0) {
            throw new IllegalArgumentException("A price cannot be negative.");
        }
        long lower = 0;
        long scaled = 0; // cents x basis points
        for (Band band : bands) {
            long upper = band.upToCents() == null ? Long.MAX_VALUE : band.upToCents();
            if (sellerPriceCents > lower) {
                long slice = Math.min(sellerPriceCents, upper) - lower;
                scaled = Math.addExact(scaled, Math.multiplyExact(slice, (long) band.rateBasisPoints()));
            }
            lower = upper;
        }
        return Math.addExact(scaled, 5_000) / 10_000;
    }

    public long buyerPriceCents(long sellerPriceCents) {
        return Math.addExact(sellerPriceCents, feeCents(sellerPriceCents));
    }
}

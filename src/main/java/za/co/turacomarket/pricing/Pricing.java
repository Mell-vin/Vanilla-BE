package za.co.turacomarket.pricing;

import java.util.List;

import org.springframework.stereotype.Service;

/** The one place that turns a seller's price into what the buyer pays. */
@Service
public class Pricing {

    private final CommissionCalculator calculator;

    Pricing(CommissionProperties properties) {
        // A bad band (a fraction of a cent or of a basis point) stops the app at startup.
        this.calculator = new CommissionCalculator(properties.bands().stream()
                .map(band -> new CommissionCalculator.Band(
                        band.upToRand() == null ? null : band.upToRand().movePointRight(2).longValueExact(),
                        band.ratePercent().movePointRight(2).intValueExact()))
                .toList());
    }

    public long buyerPriceCents(long sellerPriceCents) {
        return calculator.buyerPriceCents(sellerPriceCents);
    }

    public long feeCents(long sellerPriceCents) {
        return calculator.feeCents(sellerPriceCents);
    }

    public List<CommissionCalculator.Band> bands() {
        return calculator.bands();
    }
}

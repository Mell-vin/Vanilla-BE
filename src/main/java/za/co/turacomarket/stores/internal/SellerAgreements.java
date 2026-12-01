package za.co.turacomarket.stores.internal;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.pricing.Pricing;
import za.co.turacomarket.rules.PlatformRules;
import za.co.turacomarket.shared.ApiException;

@Service
@Transactional
public class SellerAgreements {

    private final SellerAgreementRepository agreements;

    private final PlatformRules rules;

    private final Pricing pricing;

    private final Clock clock;

    SellerAgreements(SellerAgreementRepository agreements, PlatformRules rules, Pricing pricing, Clock clock) {
        this.agreements = agreements;
        this.rules = rules;
        this.pricing = pricing;
        this.clock = clock;
    }

    public record Status(String currentVersion, boolean agreed, Instant agreedAt) {
    }

    public Status status(UUID userId) {
        Optional<SellerAgreement> current = agreements.findByUserIdAndTermsVersion(userId, rules.termsVersion());
        return new Status(rules.termsVersion(), current.isPresent(),
                current.map(SellerAgreement::getAgreedAt).orElse(null));
    }

    /** The version is the one the person was shown, so nobody agrees to text they did not see. */
    public Status agree(UUID userId, String version) {
        if (!rules.termsVersion().equals(version)) {
            throw new ApiException(HttpStatus.CONFLICT, "The seller terms have changed. Read the new version.");
        }
        if (agreements.findByUserIdAndTermsVersion(userId, version).isEmpty()) {
            String accepted = rules + " feeBands=" + pricing.bands();
            agreements.save(new SellerAgreement(userId, version, accepted, clock.instant()));
        }
        return status(userId);
    }

    public void requireCurrent(UUID userId) {
        if (agreements.findByUserIdAndTermsVersion(userId, rules.termsVersion()).isEmpty()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Accept the current seller terms first.");
        }
    }
}

package za.co.turacomarket.orders.internal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.orders.ParcelStatus;
import za.co.turacomarket.rules.PlatformRules;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shared.PageResult;
import za.co.turacomarket.stores.Stores;

/** What happens to a parcel after payment: the seller, the courier and our team. */
@Service
@Transactional
class FulfilmentService {

    private static final int PAGE_SIZE = 10;

    private static final int ADMIN_LIMIT = 100;

    private final ParcelRepository parcels;

    private final Stores stores;

    private final Stock stock;

    private final PlatformRules rules;

    private final Clock clock;

    FulfilmentService(ParcelRepository parcels, Stores stores, Stock stock, PlatformRules rules, Clock clock) {
        this.parcels = parcels;
        this.stores = stores;
        this.stock = stock;
        this.rules = rules;
        this.clock = clock;
    }

    PageResult<SellerParcelView> forSeller(Jwt token, int page) {
        int index = PageResult.index(page);
        Page<Parcel> found = parcels.paidFor(stores.ownedBy(token).id(), PageRequest.of(index, PAGE_SIZE));
        return new PageResult<>(found.map(SellerParcelView::of).getContent(), index + 1,
                Math.max(found.getTotalPages(), 1), found.getTotalElements());
    }

    SellerParcelView markReady(Jwt token, UUID id) {
        Parcel parcel = sellers(token, id);
        parcel.ready(clock.instant());
        return SellerParcelView.of(parcel);
    }

    /** The seller cannot send it: the buyer is refunded and the stock returns. */
    SellerParcelView cancel(Jwt token, UUID id, String reason) {
        Parcel parcel = sellers(token, id);
        if (parcel.getStatus() == ParcelStatus.AWAITING_PAYMENT) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Parcel not found");
        }
        parcel.cancel("Cancelled by the seller: " + reason.strip(), clock.instant());
        stock.release(parcel);
        return SellerParcelView.of(parcel);
    }

    List<AdminParcelView> open() {
        return parcels.inStatus(List.of(ParcelStatus.DISPUTED, ParcelStatus.READY, ParcelStatus.IN_TRANSIT,
                        ParcelStatus.DELIVERED, ParcelStatus.TO_PACK), PageRequest.of(0, ADMIN_LIMIT))
                .stream()
                .map(AdminParcelView::of)
                .toList();
    }

    /** Records what the courier reports, until the courier is connected. */
    AdminParcelView courier(UUID id, ParcelStatus reported) {
        Parcel parcel = any(id);
        Instant now = clock.instant();
        switch (reported) {
            case IN_TRANSIT -> parcel.moveTo(ParcelStatus.IN_TRANSIT);
            case DELIVERED -> parcel.delivered(now, now.plus(Duration.ofDays(rules.autoReleaseDays())));
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "A courier reports in transit or delivered.");
        }
        return AdminParcelView.of(parcel);
    }

    AdminParcelView resolve(UUID id, boolean refund, String note) {
        Parcel parcel = any(id);
        if (parcel.getStatus() != ParcelStatus.DISPUTED) {
            throw new ApiException(HttpStatus.CONFLICT, "Only a disputed parcel can be settled.");
        }
        if (refund) {
            parcel.refund(note.strip(), clock.instant());
        } else {
            parcel.complete(note.strip(), clock.instant());
        }
        return AdminParcelView.of(parcel);
    }

    /** Run by the housekeeping job. Does nothing if the buyer reported a problem meanwhile. */
    void autoRelease(UUID id) {
        Instant now = clock.instant();
        parcels.findById(id)
                .filter(p -> p.getStatus() == ParcelStatus.DELIVERED && p.getReleaseAt() != null
                        && !p.getReleaseAt().isAfter(now))
                .ifPresent(p -> p.complete("Released automatically after delivery.", now));
    }

    private Parcel sellers(Jwt token, UUID id) {
        return parcels.findByIdAndStoreId(id, stores.ownedBy(token).id())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Parcel not found"));
    }

    private Parcel any(UUID id) {
        return parcels.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Parcel not found"));
    }
}

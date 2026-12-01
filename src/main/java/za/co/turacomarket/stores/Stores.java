package za.co.turacomarket.stores;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.identity.UserAccounts;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.stores.internal.SellerAgreements;
import za.co.turacomarket.stores.internal.Store;
import za.co.turacomarket.stores.internal.StoreRepository;

/** The way other modules look up stores. */
@Service
@Transactional(readOnly = true)
public class Stores {

    private final StoreRepository stores;

    private final UserAccounts accounts;

    private final SellerAgreements agreements;

    Stores(StoreRepository stores, UserAccounts accounts, SellerAgreements agreements) {
        this.stores = stores;
        this.accounts = accounts;
        this.agreements = agreements;
    }

    /** A store that buyers may see. */
    public StoreSummary visible(String slug) {
        return stores.findBySlugAndStatus(slug, StoreStatus.ACTIVE)
                .map(Stores::summary)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Store not found"));
    }

    public Map<UUID, StoreSummary> byIds(Collection<UUID> ids) {
        return stores.findAllById(ids).stream()
                .map(Stores::summary)
                .collect(Collectors.toMap(StoreSummary::id, Function.identity()));
    }

    /**
     * The signed-in seller's own store. Refuses anyone who has not accepted the current
     * seller terms, or whose store is suspended.
     */
    @Transactional
    public StoreSummary sellingAs(Jwt token) {
        UUID userId = accounts.signedIn(token).id();
        agreements.requireCurrent(userId);
        Store store = stores.findByOwnerId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "You have not set up a store yet."));
        if (store.getStatus() == StoreStatus.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your store is suspended.");
        }
        return summary(store);
    }

    /**
     * The signed-in user's own store, whatever its state. Used to finish orders that
     * buyers have already paid for, even when new selling is paused.
     */
    @Transactional
    public StoreSummary ownedBy(Jwt token) {
        return stores.findByOwnerId(accounts.signedIn(token).id())
                .map(Stores::summary)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "You have not set up a store yet."));
    }

    private static StoreSummary summary(Store store) {
        return new StoreSummary(store.getId(), store.getSlug(), store.getName(),
                store.getFoodCertificateStatus() == FoodCertificateStatus.VERIFIED,
                store.getStatus() == StoreStatus.ACTIVE, store.getFulfilment().freeDeliveryOverCents());
    }
}

package za.co.turacomarket.stores.internal;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.identity.UserAccounts;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shared.ImageUpload;
import za.co.turacomarket.stores.Fulfilment;
import za.co.turacomarket.stores.StoreSlugs;
import za.co.turacomarket.stores.StoreStatus;
import za.co.turacomarket.stores.Theme;

/** What a seller does with their own store. Every change needs the current terms accepted. */
@Service
@Transactional
class SellerService {

    private final StoreRepository stores;

    private final UserAccounts accounts;

    private final SellerAgreements agreements;

    private final StoreLogoRepository logos;

    SellerService(StoreRepository stores, UserAccounts accounts, SellerAgreements agreements,
            StoreLogoRepository logos) {
        this.logos = logos;
        this.stores = stores;
        this.accounts = accounts;
        this.agreements = agreements;
    }

    SellerAgreements.Status agreementStatus(Jwt token) {
        return agreements.status(accounts.signedIn(token).id());
    }

    SellerAgreements.Status agree(Jwt token, String version) {
        return agreements.agree(accounts.signedIn(token).id(), version);
    }

    OwnStoreView mine(Jwt token) {
        return view(find(accounts.signedIn(token).id()));
    }

    OwnStoreView create(Jwt token, String slug, String name, String tagline, Fulfilment fulfilment) {
        UUID userId = accounts.signedIn(token).id();
        agreements.requireCurrent(userId);
        String problem = StoreSlugs.problem(slug);
        if (problem != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, problem);
        }
        if (stores.existsByOwnerId(userId)) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have a store.");
        }
        if (stores.existsBySlug(slug)) {
            throw new ApiException(HttpStatus.CONFLICT, "That store address is taken.");
        }
        return view(stores.save(new Store(userId, slug, name.strip(), tagline.strip(), fulfilment)));
    }

    OwnStoreView describe(Jwt token, String name, String tagline) {
        Store store = editable(token);
        store.describe(name.strip(), tagline.strip());
        return view(store);
    }

    OwnStoreView restyle(Jwt token, Theme theme) {
        Store store = editable(token);
        store.restyle(theme);
        return view(store);
    }

    OwnStoreView deliverFrom(Jwt token, Fulfilment fulfilment) {
        Store store = editable(token);
        store.deliverFrom(fulfilment);
        return view(store);
    }

    OwnStoreView submitFoodCertificate(Jwt token, String number, String municipality) {
        Store store = editable(token);
        store.submitFoodCertificate(number.strip(), municipality.strip());
        return view(store);
    }

    OwnStoreView replaceLogo(Jwt token, ImageUpload picture) {
        Store store = editable(token);
        logos.removeFor(store.getId());
        logos.save(new StoreLogo(store.getId(), picture.contentType(), picture.data()));
        return view(store);
    }

    private OwnStoreView view(Store store) {
        UUID logoId = logos.idsFor(List.of(store.getId())).stream()
                .findFirst().map(LogoRef::logoId).orElse(null);
        return OwnStoreView.of(store, logoId);
    }

    private Store editable(Jwt token) {
        UUID userId = accounts.signedIn(token).id();
        agreements.requireCurrent(userId);
        Store store = find(userId);
        if (store.getStatus() == StoreStatus.SUSPENDED) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your store is suspended.");
        }
        return store;
    }

    private Store find(UUID userId) {
        return stores.findByOwnerId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "You have not set up a store yet."));
    }
}

package za.co.turacomarket.stores.internal;

import java.util.UUID;

import za.co.turacomarket.stores.FoodCertificateStatus;
import za.co.turacomarket.stores.Fulfilment;
import za.co.turacomarket.stores.StoreStatus;
import za.co.turacomarket.stores.Theme;

/** A store as its owner and administrators see it, including private details. */
record OwnStoreView(UUID id, String slug, String name, String tagline, StoreStatus status, Theme theme,
        Fulfilment fulfilment, FoodCertificateStatus foodCertificateStatus, String foodCertificateNumber,
        String foodMunicipality, UUID logoId) {

    static OwnStoreView of(Store s, UUID logoId) {
        return new OwnStoreView(s.getId(), s.getSlug(), s.getName(), s.getTagline(), s.getStatus(), s.getTheme(),
                s.getFulfilment(), s.getFoodCertificateStatus(), s.getFoodCertificateNumber(),
                s.getFoodMunicipality(), logoId);
    }
}

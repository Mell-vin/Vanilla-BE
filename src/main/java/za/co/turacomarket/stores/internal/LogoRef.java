package za.co.turacomarket.stores.internal;

import java.util.UUID;

/** A store and its logo's address, without loading the picture. */
public record LogoRef(UUID storeId, UUID logoId) {
}

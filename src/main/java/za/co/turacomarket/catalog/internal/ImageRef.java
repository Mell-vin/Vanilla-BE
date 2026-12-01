package za.co.turacomarket.catalog.internal;

import java.util.UUID;

/** A picture's place on a product, without loading the picture itself. */
public record ImageRef(UUID productId, UUID imageId, int position) {
}

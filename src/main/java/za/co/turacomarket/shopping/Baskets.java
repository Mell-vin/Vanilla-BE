package za.co.turacomarket.shopping;

import java.util.Collection;
import java.util.UUID;

import za.co.turacomarket.catalog.ItemRef;

/** The way the orders module reads and empties a cart. */
public interface Baskets {

    Basket of(UUID userId);

    /** Removes items that have been paid for. */
    void remove(UUID userId, Collection<ItemRef> bought);
}

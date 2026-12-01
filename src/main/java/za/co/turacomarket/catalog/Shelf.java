package za.co.turacomarket.catalog;

import java.util.Collection;
import java.util.Map;

/** The way other modules look up products to buy, and keep stock right. */
public interface Shelf {

    /**
     * An item a buyer is choosing now. Answers "not found" unless buyers may see it
     * and the option exists.
     */
    Item find(String storeSlug, String productSlug, String option);

    /**
     * Items chosen earlier. Ones that can no longer be bought come back with
     * {@code available} false; deleted products are left out.
     */
    Map<ItemRef, Item> find(Collection<ItemRef> refs);

    /** Reserves stock. Returns false, changing nothing, when there is not enough. */
    boolean take(ItemRef ref, int quantity);

    /** Returns reserved stock, for an order that did not go ahead. */
    void putBack(ItemRef ref, int quantity);
}

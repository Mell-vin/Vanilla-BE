package za.co.turacomarket.orders.internal;

import org.springframework.stereotype.Component;

import za.co.turacomarket.catalog.ItemRef;
import za.co.turacomarket.catalog.Shelf;

/** Returns reserved stock when a parcel will not be sent. */
@Component
class Stock {

    private final Shelf shelf;

    Stock(Shelf shelf) {
        this.shelf = shelf;
    }

    void release(Parcel parcel) {
        for (OrderLine line : parcel.getLines()) {
            ItemRef ref = line.ref();
            if (ref != null) {
                shelf.putBack(ref, line.getQuantity());
            }
        }
    }
}

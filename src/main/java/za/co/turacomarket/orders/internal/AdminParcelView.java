package za.co.turacomarket.orders.internal;

import java.util.UUID;

import za.co.turacomarket.orders.ParcelStatus;

record AdminParcelView(UUID id, String orderNumber, int position, String storeName, String recipientName,
        ParcelStatus status, long paidCents, String problem) {

    static AdminParcelView of(Parcel p) {
        CustomerOrder order = p.getCustomerOrder();
        return new AdminParcelView(p.getId(), order.getNumber(), p.getPosition(), p.getStoreName(),
                order.getAddress().recipientName(), p.getStatus(), p.getItemsCents() + p.getDeliveryCents(),
                p.getProblem());
    }
}

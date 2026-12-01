package za.co.turacomarket.orders.internal;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import za.co.turacomarket.orders.ParcelStatus;

/**
 * A parcel as its seller sees it. Of the buyer, only what is needed to recognise the
 * parcel is shown: the courier gets the full address.
 */
record SellerParcelView(UUID id, String orderNumber, int position, ParcelStatus status, Instant paidAt,
        String recipientName, String suburb, String city, List<Line> lines, long sellerItemsCents,
        long feeCents, long courierFeeCents, long payoutCents, boolean canMarkReady, boolean canCancel,
        String problem, String note) {

    record Line(String name, String option, int quantity, long sellerUnitCents) {
    }

    static SellerParcelView of(Parcel p) {
        CustomerOrder order = p.getCustomerOrder();
        DeliveryAddress to = order.getAddress();
        return new SellerParcelView(p.getId(), order.getNumber(), p.getPosition(), p.getStatus(), order.getPaidAt(),
                to.recipientName(), to.suburb(), to.city(),
                p.getLines().stream()
                        .map(l -> new Line(l.getName(), l.getOptionLabel(), l.getQuantity(), l.getSellerUnitCents()))
                        .toList(),
                p.getSellerItemsCents(), p.getItemsCents() - p.getSellerItemsCents(), p.getSellerDeliveryCents(),
                p.payoutCents(), p.getStatus().canBecome(ParcelStatus.READY),
                p.getStatus().canBecome(ParcelStatus.CANCELLED), p.getProblem(), p.getNote());
    }
}

package za.co.turacomarket.orders.internal;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import za.co.turacomarket.orders.ParcelStatus;

/** An order as its buyer sees it. */
record OrderView(String number, String status, Instant placedAt, Instant payBy, boolean canPay,
        DeliveryAddress address, long itemsCents, long deliveryCents, long totalCents, List<ParcelView> parcels) {

    record ParcelView(UUID id, int position, String storeSlug, String storeName, ParcelStatus status,
            long itemsCents, long deliveryCents, Instant releaseAt, boolean canConfirm, boolean canReport,
            String problem, String note, List<Line> lines) {
    }

    record Line(String productSlug, String name, String categorySlug, String option, UUID imageId, int quantity,
            long unitCents) {
    }

    static OrderView of(CustomerOrder order, boolean canPay) {
        return new OrderView(order.getNumber(), order.getStatus().name(), order.getPlacedAt(), order.getPayBy(),
                canPay, order.getAddress(), order.getItemsCents(), order.getDeliveryCents(),
                order.getItemsCents() + order.getDeliveryCents(),
                order.getParcels().stream().map(OrderView::parcel).toList());
    }

    private static ParcelView parcel(Parcel p) {
        return new ParcelView(p.getId(), p.getPosition(), p.getStoreSlug(), p.getStoreName(), p.getStatus(),
                p.getItemsCents(), p.getDeliveryCents(), p.getReleaseAt(), BuyerRules.canConfirm(p.getStatus()),
                p.getStatus().canBecome(ParcelStatus.DISPUTED), p.getProblem(), p.getNote(),
                p.getLines().stream()
                        .map(l -> new Line(l.getProductSlug(), l.getName(), l.getCategorySlug(), l.getOptionLabel(),
                                l.getImageId(), l.getQuantity(), l.getUnitCents()))
                        .toList());
    }
}

package za.co.turacomarket.orders.internal;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.springframework.http.HttpStatus;

import za.co.turacomarket.orders.ParcelStatus;
import za.co.turacomarket.orders.Payouts;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shopping.Basket;

/** One seller's part of an order. Every change of status goes through {@link #moveTo}. */
@Entity
@Table(name = "parcel")
class Parcel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false, updatable = false)
    private CustomerOrder customerOrder;

    @Column(name = "store_id", nullable = false, updatable = false)
    private UUID storeId;

    @Column(name = "store_slug", nullable = false, updatable = false)
    private String storeSlug;

    @Column(name = "store_name", nullable = false, updatable = false)
    private String storeName;

    @Column(nullable = false, updatable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ParcelStatus status = ParcelStatus.AWAITING_PAYMENT;

    @Column(name = "items_cents", nullable = false, updatable = false)
    private long itemsCents;

    @Column(name = "delivery_cents", nullable = false, updatable = false)
    private long deliveryCents;

    @Column(name = "seller_items_cents", nullable = false, updatable = false)
    private long sellerItemsCents;

    @Column(name = "seller_delivery_cents", nullable = false, updatable = false)
    private long sellerDeliveryCents;

    @Column(name = "ready_at")
    private Instant readyAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    @Column(name = "release_at")
    private Instant releaseAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    private String problem;

    private String note;

    @Version
    private long version;

    @OneToMany(mappedBy = "parcel", cascade = CascadeType.ALL)
    @OrderBy("position")
    private List<OrderLine> lines = new ArrayList<>();

    protected Parcel() {
        // For JPA.
    }

    Parcel(CustomerOrder order, int position, Basket.Parcel from) {
        this.customerOrder = order;
        this.position = position;
        this.storeId = from.storeId();
        this.storeSlug = from.storeSlug();
        this.storeName = from.storeName();
        this.itemsCents = from.itemsCents();
        this.deliveryCents = from.deliveryCents();
        this.sellerDeliveryCents = from.sellerDeliveryCents();
        for (Basket.Line line : from.lines()) {
            lines.add(new OrderLine(this, lines.size() + 1, line.item(), line.quantity()));
            sellerItemsCents += line.item().sellerPriceCents() * line.quantity();
        }
    }

    void moveTo(ParcelStatus target) {
        if (!status.canBecome(target)) {
            throw new ApiException(HttpStatus.CONFLICT, "This parcel has moved on. Refresh the page.");
        }
        status = target;
    }

    void ready(Instant now) {
        moveTo(ParcelStatus.READY);
        readyAt = now;
    }

    /** The courier reports delivery: the payment now releases by itself unless disputed. */
    void delivered(Instant now, Instant releaseWhen) {
        moveTo(ParcelStatus.DELIVERED);
        deliveredAt = now;
        releaseAt = releaseWhen;
    }

    void dispute(String reported) {
        moveTo(ParcelStatus.DISPUTED);
        problem = reported;
        releaseAt = null;
    }

    /** Releases the payment to the seller. */
    void complete(String reason, Instant now) {
        close(ParcelStatus.COMPLETED, reason, now);
    }

    void refund(String reason, Instant now) {
        close(ParcelStatus.REFUNDED, reason, now);
    }

    void cancel(String reason, Instant now) {
        close(ParcelStatus.CANCELLED, reason, now);
    }

    private void close(ParcelStatus target, String reason, Instant now) {
        moveTo(target);
        note = reason;
        closedAt = now;
        releaseAt = null;
    }

    long payoutCents() {
        return Payouts.cents(sellerItemsCents, sellerDeliveryCents);
    }

    UUID getId() {
        return id;
    }

    CustomerOrder getCustomerOrder() {
        return customerOrder;
    }

    UUID getStoreId() {
        return storeId;
    }

    String getStoreSlug() {
        return storeSlug;
    }

    String getStoreName() {
        return storeName;
    }

    int getPosition() {
        return position;
    }

    ParcelStatus getStatus() {
        return status;
    }

    long getItemsCents() {
        return itemsCents;
    }

    long getDeliveryCents() {
        return deliveryCents;
    }

    long getSellerItemsCents() {
        return sellerItemsCents;
    }

    long getSellerDeliveryCents() {
        return sellerDeliveryCents;
    }

    Instant getReleaseAt() {
        return releaseAt;
    }

    String getProblem() {
        return problem;
    }

    String getNote() {
        return note;
    }

    List<OrderLine> getLines() {
        return lines;
    }
}

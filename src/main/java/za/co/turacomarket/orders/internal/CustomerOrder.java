package za.co.turacomarket.orders.internal;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import org.springframework.http.HttpStatus;

import za.co.turacomarket.orders.ParcelStatus;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shopping.Basket;

/** One checkout. It holds a parcel for each seller. */
@Entity
@Table(name = "customer_order")
class CustomerOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String number;

    @Column(name = "buyer_id", nullable = false, updatable = false)
    private UUID buyerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status = OrderStatus.AWAITING_PAYMENT;

    @Embedded
    private DeliveryAddress address;

    @Column(name = "items_cents", nullable = false, updatable = false)
    private long itemsCents;

    @Column(name = "delivery_cents", nullable = false, updatable = false)
    private long deliveryCents;

    @Column(name = "placed_at", nullable = false, updatable = false)
    private Instant placedAt;

    @Column(name = "pay_by", nullable = false, updatable = false)
    private Instant payBy;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "payment_reference")
    private String paymentReference;

    @Version
    private long version;

    @OneToMany(mappedBy = "customerOrder", cascade = CascadeType.ALL)
    @OrderBy("position")
    private List<Parcel> parcels = new ArrayList<>();

    protected CustomerOrder() {
        // For JPA.
    }

    /** Copies the cart's prices and names, so later changes do not alter the order. */
    CustomerOrder(String number, UUID buyerId, DeliveryAddress address, Basket basket, Instant placedAt,
            Instant payBy) {
        this.number = number;
        this.buyerId = buyerId;
        this.address = address;
        this.itemsCents = basket.itemsCents();
        this.deliveryCents = basket.deliveryCents();
        this.placedAt = placedAt;
        this.payBy = payBy;
        for (Basket.Parcel parcel : basket.parcels()) {
            parcels.add(new Parcel(this, parcels.size() + 1, parcel));
        }
    }

    boolean payable(Instant now) {
        return status == OrderStatus.AWAITING_PAYMENT && !now.isAfter(payBy);
    }

    void pay(String reference, Instant now) {
        if (!payable(now)) {
            throw new ApiException(HttpStatus.CONFLICT, status == OrderStatus.PAID
                    ? "This order is already paid."
                    : "This order has expired. Check out again.");
        }
        status = OrderStatus.PAID;
        paidAt = now;
        paymentReference = reference;
        parcels.forEach(p -> p.moveTo(ParcelStatus.TO_PACK));
    }

    /** Cancels an order that was never paid. */
    void cancelUnpaid(String reason, Instant now) {
        if (status != OrderStatus.AWAITING_PAYMENT) {
            throw new ApiException(HttpStatus.CONFLICT, "Only an unpaid order can be cancelled.");
        }
        status = OrderStatus.CANCELLED;
        parcels.forEach(p -> p.cancel(reason, now));
    }

    UUID getId() {
        return id;
    }

    String getNumber() {
        return number;
    }

    UUID getBuyerId() {
        return buyerId;
    }

    OrderStatus getStatus() {
        return status;
    }

    DeliveryAddress getAddress() {
        return address;
    }

    long getItemsCents() {
        return itemsCents;
    }

    long getDeliveryCents() {
        return deliveryCents;
    }

    Instant getPlacedAt() {
        return placedAt;
    }

    Instant getPayBy() {
        return payBy;
    }

    Instant getPaidAt() {
        return paidAt;
    }

    List<Parcel> getParcels() {
        return parcels;
    }
}

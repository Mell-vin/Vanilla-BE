package za.co.turacomarket.orders.internal;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** The address a buyer asked us to remember. */
@Entity
@Table(name = "saved_address")
class SavedAddress {

    @Id
    @Column(name = "user_id")
    private UUID userId;

    @Embedded
    private DeliveryAddress address;

    protected SavedAddress() {
        // For JPA.
    }

    SavedAddress(UUID userId, DeliveryAddress address) {
        this.userId = userId;
        this.address = address;
    }

    DeliveryAddress getAddress() {
        return address;
    }
}

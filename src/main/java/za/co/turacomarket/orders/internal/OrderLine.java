package za.co.turacomarket.orders.internal;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import za.co.turacomarket.catalog.Item;
import za.co.turacomarket.catalog.ItemRef;

/** What was bought, as it was named and priced at the time. */
@Entity
@Table(name = "order_line")
class OrderLine {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parcel_id", nullable = false, updatable = false)
    private Parcel parcel;

    @Column(nullable = false, updatable = false)
    private int position;

    /** Null if the product has since been deleted. */
    @Column(name = "product_id", updatable = false)
    private UUID productId;

    @Column(name = "product_slug", nullable = false, updatable = false)
    private String productSlug;

    @Column(nullable = false, updatable = false)
    private String name;

    @Column(name = "category_slug", nullable = false, updatable = false)
    private String categorySlug;

    @Column(name = "option_label", nullable = false, updatable = false)
    private String optionLabel;

    @Column(name = "image_id", updatable = false)
    private UUID imageId;

    @Column(nullable = false, updatable = false)
    private int quantity;

    @Column(name = "unit_cents", nullable = false, updatable = false)
    private long unitCents;

    @Column(name = "seller_unit_cents", nullable = false, updatable = false)
    private long sellerUnitCents;

    protected OrderLine() {
        // For JPA.
    }

    OrderLine(Parcel parcel, int position, Item item, int quantity) {
        this.parcel = parcel;
        this.position = position;
        this.productId = item.productId();
        this.productSlug = item.productSlug();
        this.name = item.name();
        this.categorySlug = item.categorySlug();
        this.optionLabel = item.option();
        this.imageId = item.imageId();
        this.quantity = quantity;
        this.unitCents = item.priceCents();
        this.sellerUnitCents = item.sellerPriceCents();
    }

    ItemRef ref() {
        return productId == null ? null : new ItemRef(productId, optionLabel);
    }

    String getProductSlug() {
        return productSlug;
    }

    String getName() {
        return name;
    }

    String getCategorySlug() {
        return categorySlug;
    }

    String getOptionLabel() {
        return optionLabel;
    }

    UUID getImageId() {
        return imageId;
    }

    int getQuantity() {
        return quantity;
    }

    long getUnitCents() {
        return unitCents;
    }

    long getSellerUnitCents() {
        return sellerUnitCents;
    }
}

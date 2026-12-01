package za.co.turacomarket.stores.internal;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import za.co.turacomarket.stores.FoodCertificateStatus;
import za.co.turacomarket.stores.Fulfilment;
import za.co.turacomarket.stores.StoreStatus;
import za.co.turacomarket.stores.Theme;

@Entity
@Table(name = "store")
public class Store {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "owner_id", nullable = false, updatable = false)
    private UUID ownerId;

    /** Never changes, so shared links keep working. */
    @Column(nullable = false, updatable = false)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String tagline;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StoreStatus status = StoreStatus.PENDING;

    @Embedded
    private Theme theme = Theme.DEFAULT;

    @Embedded
    private Fulfilment fulfilment;

    @Enumerated(EnumType.STRING)
    @Column(name = "food_certificate_status", nullable = false)
    private FoodCertificateStatus foodCertificateStatus = FoodCertificateStatus.NONE;

    @Column(name = "food_certificate_number")
    private String foodCertificateNumber;

    @Column(name = "food_municipality")
    private String foodMunicipality;

    @Column(name = "food_confirmed_by")
    private String foodConfirmedBy;

    @Column(name = "food_confirmed_on")
    private LocalDate foodConfirmedOn;

    @Column(name = "updated_at", nullable = false, insertable = false)
    private Instant updatedAt;

    protected Store() {
        // For JPA.
    }

    Store(UUID ownerId, String slug, String name, String tagline, Fulfilment fulfilment) {
        this.ownerId = ownerId;
        this.slug = slug;
        this.name = name;
        this.tagline = tagline;
        this.fulfilment = fulfilment;
    }

    void describe(String newName, String newTagline) {
        name = newName;
        tagline = newTagline;
        touched();
    }

    void restyle(Theme newTheme) {
        theme = newTheme;
        touched();
    }

    void deliverFrom(Fulfilment newFulfilment) {
        fulfilment = newFulfilment;
        touched();
    }

    /** A new or changed certificate must be checked again before food can be listed. */
    void submitFoodCertificate(String number, String municipality) {
        foodCertificateNumber = number;
        foodMunicipality = municipality;
        foodCertificateStatus = FoodCertificateStatus.PENDING;
        foodConfirmedBy = null;
        foodConfirmedOn = null;
        touched();
    }

    void confirmFoodCertificate(String official, LocalDate date) {
        foodCertificateStatus = FoodCertificateStatus.VERIFIED;
        foodConfirmedBy = official;
        foodConfirmedOn = date;
        touched();
    }

    void rejectFoodCertificate() {
        foodCertificateStatus = FoodCertificateStatus.REJECTED;
        foodConfirmedBy = null;
        foodConfirmedOn = null;
        touched();
    }

    void changeStatus(StoreStatus newStatus) {
        status = newStatus;
        touched();
    }

    private void touched() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getName() {
        return name;
    }

    public String getTagline() {
        return tagline;
    }

    public StoreStatus getStatus() {
        return status;
    }

    public Theme getTheme() {
        return theme;
    }

    public Fulfilment getFulfilment() {
        return fulfilment;
    }

    public FoodCertificateStatus getFoodCertificateStatus() {
        return foodCertificateStatus;
    }

    public String getFoodCertificateNumber() {
        return foodCertificateNumber;
    }

    public String getFoodMunicipality() {
        return foodMunicipality;
    }
}

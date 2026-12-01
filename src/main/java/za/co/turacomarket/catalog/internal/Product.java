package za.co.turacomarket.catalog.internal;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "product")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "store_id", nullable = false, updatable = false)
    private UUID storeId;

    @Column(name = "category_id", nullable = false)
    private UUID categoryId;

    /** Never changes, so shared links keep working. */
    @Column(nullable = false, updatable = false)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(name = "in_the_box", nullable = false)
    private String inTheBox;

    private String ingredients;

    @Column(name = "option_name")
    private String optionName;

    @ElementCollection
    @CollectionTable(name = "product_option", joinColumns = @JoinColumn(name = "product_id"))
    @OrderColumn(name = "position")
    private List<ProductOption> options = new ArrayList<>();

    @Column(name = "price_cents", nullable = false)
    private long priceCents;

    @Column(name = "special_price_cents")
    private Long specialPriceCents;

    @Column(name = "special_ends_on")
    private LocalDate specialEndsOn;

    @Column(nullable = false)
    private int stock;

    @Column(name = "length_cm", nullable = false, precision = 6, scale = 1)
    private BigDecimal lengthCm;

    @Column(name = "width_cm", nullable = false, precision = 6, scale = 1)
    private BigDecimal widthCm;

    @Column(name = "height_cm", nullable = false, precision = 6, scale = 1)
    private BigDecimal heightCm;

    @Column(name = "weight_kg", nullable = false, precision = 7, scale = 3)
    private BigDecimal weightKg;

    @Column(nullable = false)
    private boolean food;

    @Column(nullable = false)
    private boolean published;

    @Column(name = "updated_at", nullable = false, insertable = false)
    private Instant updatedAt;

    protected Product() {
        // For JPA.
    }

    Product(UUID storeId, String slug) {
        this.storeId = storeId;
        this.slug = slug;
    }

    void apply(ProductDetails d) {
        categoryId = d.categoryId();
        name = d.name().strip();
        description = d.description().strip();
        inTheBox = d.inTheBox().strip();
        ingredients = d.ingredients() == null || d.ingredients().isBlank() ? null : d.ingredients().strip();
        optionName = d.options().isEmpty() ? null : d.optionName();
        options.clear();
        options.addAll(d.options());
        priceCents = d.priceCents();
        specialPriceCents = d.specialPriceCents();
        specialEndsOn = d.specialEndsOn();
        stock = d.stock();
        lengthCm = d.lengthCm();
        widthCm = d.widthCm();
        heightCm = d.heightCm();
        weightKg = d.weightKg();
        food = d.food();
        published = d.published();
        updatedAt = Instant.now();
    }

    ProductDetails details() {
        return new ProductDetails(categoryId, name, description, inTheBox, ingredients, optionName,
                List.copyOf(options), priceCents, specialPriceCents, specialEndsOn, stock, lengthCm, widthCm,
                heightCm, weightKg, food, published);
    }

    public UUID getId() {
        return id;
    }

    public UUID getStoreId() {
        return storeId;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public String getSlug() {
        return slug;
    }
}

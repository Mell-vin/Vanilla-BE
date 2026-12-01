package za.co.turacomarket.catalog.internal;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** What a seller types for a product. Prices are the seller's own, in cents. */
public record ProductDetails(
        @NotNull UUID categoryId,
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 5000) String description,
        @NotBlank @Size(max = 1000) String inTheBox,
        @Size(max = 2000) String ingredients,
        @Size(max = 60) String optionName,
        @NotNull @Size(max = 30) List<@NotNull @Valid ProductOption> options,
        @Positive @Max(MAX_PRICE_CENTS) long priceCents,
        @Positive Long specialPriceCents,
        LocalDate specialEndsOn,
        @Min(0) @Max(1_000_000) int stock,
        @NotNull @DecimalMin("0.1") @Digits(integer = 5, fraction = 1) BigDecimal lengthCm,
        @NotNull @DecimalMin("0.1") @Digits(integer = 5, fraction = 1) BigDecimal widthCm,
        @NotNull @DecimalMin("0.1") @Digits(integer = 5, fraction = 1) BigDecimal heightCm,
        @NotNull @DecimalMin("0.001") @DecimalMax("9999") @Digits(integer = 4, fraction = 3) BigDecimal weightKg,
        boolean food,
        boolean published) {

    /** R1 000 000. */
    public static final long MAX_PRICE_CENTS = 100_000_000L;

    /** Rules that involve more than one field. Returns null when all is well. */
    String problem() {
        if (specialPriceCents != null && specialPriceCents >= priceCents) {
            return "The special price must be lower than your price.";
        }
        boolean optionSpecial = options.stream().anyMatch(o -> o.specialPriceCents() != null);
        if (options.stream().anyMatch(o -> o.specialPriceCents() != null && o.specialPriceCents() >= o.priceCents())) {
            return "Each option's special price must be lower than its price.";
        }
        if (specialPriceCents == null && optionSpecial) {
            return "Set a special price on the product before giving options one.";
        }
        if ((specialPriceCents == null) != (specialEndsOn == null)) {
            return "A special needs both a price and an end date.";
        }
        if (options.stream().map(o -> o.label().strip().toLowerCase(java.util.Locale.ROOT)).distinct().count()
                != options.size()) {
            return "Each option needs a different label.";
        }
        return null;
    }
}

package za.co.turacomarket.pricing;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** {@code turaco.commission} in application.yaml. */
@Validated
@ConfigurationProperties("turaco.commission")
public record CommissionProperties(@NotEmpty List<@Valid Band> bands) {

    public record Band(
            @DecimalMin("0.01") BigDecimal upToRand,
            @NotNull @DecimalMin("0") @DecimalMax("100") BigDecimal ratePercent) {
    }
}

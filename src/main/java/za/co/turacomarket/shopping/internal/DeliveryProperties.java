package za.co.turacomarket.shopping.internal;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * {@code turaco.delivery}. One flat fee per parcel, until the courier's own quotes are
 * connected.
 */
@Validated
@ConfigurationProperties("turaco.delivery")
record DeliveryProperties(@DefaultValue("99") @Min(0) long flatFeeRand) {

    long flatFeeCents() {
        return flatFeeRand * 100;
    }
}

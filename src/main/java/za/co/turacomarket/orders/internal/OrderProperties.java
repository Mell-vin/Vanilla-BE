package za.co.turacomarket.orders.internal;

import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/**
 * {@code turaco.orders}.
 *
 * @param unpaidMinutes     how long stock is held for an order awaiting payment
 * @param simulatedPayments lets orders be marked paid without money. Local development
 *                          only: while it is off, checkout is refused
 */
@Validated
@ConfigurationProperties("turaco.orders")
record OrderProperties(
        @DefaultValue("30") @Min(1) int unpaidMinutes,
        @DefaultValue("false") boolean simulatedPayments) {
}

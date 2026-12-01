package za.co.turacomarket.orders.internal;

import java.time.Clock;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import za.co.turacomarket.orders.ParcelStatus;

/**
 * Cancels orders nobody paid for and releases payments that are due. Each one is its
 * own transaction, so a failure does not hold up the rest.
 */
@Component
class Housekeeping {

    private static final Logger log = LoggerFactory.getLogger(Housekeeping.class);

    private final OrderRepository orders;

    private final ParcelRepository parcels;

    private final CheckoutService checkout;

    private final FulfilmentService fulfilment;

    private final Clock clock;

    Housekeeping(OrderRepository orders, ParcelRepository parcels, CheckoutService checkout,
            FulfilmentService fulfilment, Clock clock) {
        this.orders = orders;
        this.parcels = parcels;
        this.checkout = checkout;
        this.fulfilment = fulfilment;
        this.clock = clock;
    }

    @Scheduled(initialDelayString = "PT30S", fixedDelayString = "PT1M")
    void run() {
        each(orders.idsPastDue(OrderStatus.AWAITING_PAYMENT, clock.instant()), checkout::expire);
        each(parcels.idsDueForRelease(ParcelStatus.DELIVERED, clock.instant()), fulfilment::autoRelease);
    }

    private static void each(List<UUID> ids, Consumer<UUID> action) {
        for (UUID id : ids) {
            try {
                action.accept(id);
            } catch (RuntimeException problem) {
                log.warn("Housekeeping failed for {}", id, problem);
            }
        }
    }
}

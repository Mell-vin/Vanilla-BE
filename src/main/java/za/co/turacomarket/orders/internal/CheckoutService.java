package za.co.turacomarket.orders.internal;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.catalog.ItemRef;
import za.co.turacomarket.catalog.Shelf;
import za.co.turacomarket.identity.UserAccounts;
import za.co.turacomarket.orders.ParcelStatus;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shared.PageResult;
import za.co.turacomarket.shopping.Basket;
import za.co.turacomarket.shopping.Baskets;

/** What a buyer does. The buyer always comes from the token. */
@Service
@Transactional
class CheckoutService {

    private static final int PAGE_SIZE = 10;

    private final OrderRepository orders;

    private final SavedAddressRepository addresses;

    private final Baskets baskets;

    private final Shelf shelf;

    private final Stock stock;

    private final UserAccounts accounts;

    private final OrderProperties settings;

    private final Clock clock;

    CheckoutService(OrderRepository orders, SavedAddressRepository addresses, Baskets baskets, Shelf shelf,
            Stock stock, UserAccounts accounts, OrderProperties settings, Clock clock) {
        this.orders = orders;
        this.addresses = addresses;
        this.baskets = baskets;
        this.shelf = shelf;
        this.stock = stock;
        this.accounts = accounts;
        this.settings = settings;
        this.clock = clock;
    }

    /**
     * Turns the cart into an order and reserves its stock. The cart is emptied only
     * once the order is paid.
     */
    OrderView checkout(Jwt token, DeliveryAddress address, boolean remember, long expectedTotalCents) {
        requirePayments();
        UUID buyer = user(token);
        orders.lockCheckout(buyer.toString());
        Instant now = now();
        // A new checkout replaces any the buyer left unpaid, freeing their stock.
        orders.findByBuyerIdAndStatus(buyer, OrderStatus.AWAITING_PAYMENT)
                .forEach(old -> cancel(old, "Replaced by a new checkout.", now));

        Basket basket = baskets.of(buyer);
        List<Basket.Line> lines = basket.lines();
        if (lines.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Your cart is empty.");
        }
        lines.stream().filter(l -> l.problem() != null).findFirst().ifPresent(l -> {
            throw new ApiException(HttpStatus.CONFLICT, l.item().name() + ": " + l.problem());
        });
        if (basket.totalCents() != expectedTotalCents) {
            throw new ApiException(HttpStatus.CONFLICT, "A price changed. Check the new total and try again.");
        }
        // Always in the same order, so two buyers cannot block each other.
        lines.stream()
                .sorted(Comparator.comparing((Basket.Line l) -> l.item().productId()))
                .forEach(line -> {
                    ItemRef ref = new ItemRef(line.item().productId(), line.item().option());
                    if (!shelf.take(ref, line.quantity())) {
                        throw new ApiException(HttpStatus.CONFLICT,
                                line.item().name() + " has just sold out. Check your cart.");
                    }
                });

        if (remember) {
            addresses.save(new SavedAddress(buyer, address));
        }
        CustomerOrder order = new CustomerOrder("TM-" + orders.nextNumber(), buyer, address, basket, now,
                now.plus(Duration.ofMinutes(settings.unpaidMinutes())));
        return view(orders.save(order));
    }

    /** Stands in for the payment provider until one is connected. */
    OrderView paySimulated(Jwt token, String number) {
        requirePayments();
        UUID buyer = user(token);
        CustomerOrder order = mine(buyer, number);
        order.pay("SIMULATED-" + UUID.randomUUID(), now());
        baskets.remove(buyer, order.getParcels().stream()
                .flatMap(p -> p.getLines().stream())
                .map(OrderLine::ref)
                .filter(Objects::nonNull)
                .toList());
        return view(order);
    }

    OrderView cancelUnpaid(Jwt token, String number) {
        CustomerOrder order = mine(user(token), number);
        cancel(order, "Cancelled by the buyer before payment.", now());
        return view(order);
    }

    OrderView confirmReceipt(Jwt token, String number, UUID parcelId) {
        CustomerOrder order = mine(user(token), number);
        Parcel parcel = parcel(order, parcelId);
        if (!BuyerRules.canConfirm(parcel.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "This parcel cannot be confirmed now.");
        }
        parcel.complete("The buyer confirmed receipt.", now());
        return view(order);
    }

    OrderView reportProblem(Jwt token, String number, UUID parcelId, String description) {
        CustomerOrder order = mine(user(token), number);
        Parcel parcel = parcel(order, parcelId);
        if (!parcel.getStatus().canBecome(ParcelStatus.DISPUTED)) {
            throw new ApiException(HttpStatus.CONFLICT, "A problem cannot be reported on this parcel now.");
        }
        parcel.dispute(description.strip());
        return view(order);
    }

    PageResult<OrderView> list(Jwt token, int page) {
        int index = PageResult.index(page);
        Page<CustomerOrder> found = orders.findByBuyerIdOrderByPlacedAtDescIdAsc(user(token),
                PageRequest.of(index, PAGE_SIZE));
        return new PageResult<>(found.map(this::view).getContent(), index + 1,
                Math.max(found.getTotalPages(), 1), found.getTotalElements());
    }

    OrderView get(Jwt token, String number) {
        return view(mine(user(token), number));
    }

    DeliveryAddress savedAddress(Jwt token) {
        return addresses.findById(user(token)).map(SavedAddress::getAddress).orElse(null);
    }

    void forgetAddress(Jwt token) {
        addresses.findById(user(token)).ifPresent(addresses::delete);
    }

    /** Run by the housekeeping job. Does nothing if the order was paid meanwhile. */
    void expire(UUID orderId) {
        Instant now = now();
        orders.findById(orderId)
                .filter(o -> o.getStatus() == OrderStatus.AWAITING_PAYMENT && now.isAfter(o.getPayBy()))
                .ifPresent(o -> cancel(o, "Not paid in time.", now));
    }

    private void cancel(CustomerOrder order, String reason, Instant now) {
        order.cancelUnpaid(reason, now);
        order.getParcels().forEach(stock::release);
    }

    private void requirePayments() {
        if (!settings.simulatedPayments()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Payments are not set up yet.");
        }
    }

    private OrderView view(CustomerOrder order) {
        return OrderView.of(order, settings.simulatedPayments() && order.payable(now()));
    }

    private CustomerOrder mine(UUID buyer, String number) {
        // Another buyer's order number answers the same as one that does not exist.
        return orders.findByNumberAndBuyerId(number, buyer)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private static Parcel parcel(CustomerOrder order, UUID id) {
        return order.getParcels().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Parcel not found"));
    }

    private UUID user(Jwt token) {
        return accounts.signedIn(token).id();
    }

    /** The database keeps microseconds. */
    private Instant now() {
        return clock.instant().truncatedTo(ChronoUnit.MICROS);
    }
}

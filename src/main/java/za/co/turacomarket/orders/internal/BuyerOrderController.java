package za.co.turacomarket.orders.internal;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.shared.PageResult;

@RestController
@RequestMapping("/api/v1")
class BuyerOrderController {

    /** @param expectedTotalCents the total the buyer was shown */
    record CheckoutRequest(
            @NotNull @Valid DeliveryAddress address,
            boolean saveAddress,
            @AssertTrue(message = "Accept the buyer terms") boolean acceptTerms,
            @Positive long expectedTotalCents) {
    }

    record Problem(@NotBlank @Size(max = 1000) String description) {
    }

    record Saved(DeliveryAddress address) {
    }

    private final CheckoutService checkout;

    BuyerOrderController(CheckoutService checkout) {
        this.checkout = checkout;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Turn the cart into an order awaiting payment")
    OrderView place(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody CheckoutRequest request) {
        return checkout.checkout(token, request.address(), request.saveAddress(), request.expectedTotalCents());
    }

    @GetMapping("/orders")
    PageResult<OrderView> list(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @RequestParam(defaultValue = "1") int page) {
        return checkout.list(token, page);
    }

    @GetMapping("/orders/{number}")
    OrderView get(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable String number) {
        return checkout.get(token, number);
    }

    @PostMapping("/orders/{number}/pay")
    @Operation(summary = "Simulated payment, for local development")
    OrderView pay(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable String number) {
        return checkout.paySimulated(token, number);
    }

    @PostMapping("/orders/{number}/cancel")
    OrderView cancel(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable String number) {
        return checkout.cancelUnpaid(token, number);
    }

    @PostMapping("/orders/{number}/parcels/{parcel}/received")
    @Operation(summary = "Confirm receipt, which releases the payment to the seller")
    OrderView received(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable String number,
            @PathVariable UUID parcel) {
        return checkout.confirmReceipt(token, number, parcel);
    }

    @PostMapping("/orders/{number}/parcels/{parcel}/problem")
    @Operation(summary = "Report a problem, which keeps the payment held")
    OrderView problem(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable String number,
            @PathVariable UUID parcel, @Valid @RequestBody Problem request) {
        return checkout.reportProblem(token, number, parcel, request.description());
    }

    @GetMapping("/address")
    Saved address(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token) {
        return new Saved(checkout.savedAddress(token));
    }

    @DeleteMapping("/address")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void forgetAddress(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token) {
        checkout.forgetAddress(token);
    }
}

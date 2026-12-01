package za.co.turacomarket.orders.internal;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.shared.PageResult;

@RestController
@RequestMapping("/api/v1/seller/orders")
class SellerOrderController {

    record Reason(@NotBlank @Size(max = 300) String reason) {
    }

    private final FulfilmentService fulfilment;

    SellerOrderController(FulfilmentService fulfilment) {
        this.fulfilment = fulfilment;
    }

    @GetMapping
    PageResult<SellerParcelView> list(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @RequestParam(defaultValue = "1") int page) {
        return fulfilment.forSeller(token, page);
    }

    @PostMapping("/{id}/ready")
    @Operation(summary = "The parcel is packed and ready for collection")
    SellerParcelView ready(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable UUID id) {
        return fulfilment.markReady(token, id);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a parcel that cannot be sent, refunding the buyer")
    SellerParcelView cancel(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable UUID id,
            @Valid @RequestBody Reason request) {
        return fulfilment.cancel(token, id, request.reason());
    }
}

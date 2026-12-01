package za.co.turacomarket.orders.internal;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.orders.ParcelStatus;

/** Under /api/v1/admin, so only administrators reach it. */
@RestController
@RequestMapping("/api/v1/admin/parcels")
class AdminParcelController {

    record CourierReport(@NotNull ParcelStatus status) {
    }

    record Resolution(boolean refund, @NotBlank @Size(max = 300) String note) {
    }

    private final FulfilmentService fulfilment;

    AdminParcelController(FulfilmentService fulfilment) {
        this.fulfilment = fulfilment;
    }

    @GetMapping
    @Operation(summary = "Paid parcels that are not finished, oldest first")
    List<AdminParcelView> open() {
        return fulfilment.open();
    }

    @PostMapping("/{id}/courier")
    @Operation(summary = "Record a courier update, until the courier is connected")
    AdminParcelView courier(@PathVariable UUID id, @Valid @RequestBody CourierReport report) {
        return fulfilment.courier(id, report.status());
    }

    @PostMapping("/{id}/resolve")
    @Operation(summary = "Settle a dispute: refund the buyer or pay the seller")
    AdminParcelView resolve(@PathVariable UUID id, @Valid @RequestBody Resolution resolution) {
        return fulfilment.resolve(id, resolution.refund(), resolution.note());
    }
}

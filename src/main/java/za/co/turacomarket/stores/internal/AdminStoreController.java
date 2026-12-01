package za.co.turacomarket.stores.internal;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.stores.FoodCertificateStatus;
import za.co.turacomarket.stores.StoreStatus;

/** Security lets only administrators reach {@code /api/v1/admin}. */
@RestController
@RequestMapping("/api/v1/admin/stores")
@Transactional
class AdminStoreController {

    private static final Logger log = LoggerFactory.getLogger(AdminStoreController.class);

    private final StoreRepository stores;

    private final Clock clock;

    private final StoreLogoRepository logos;

    AdminStoreController(StoreRepository stores, StoreLogoRepository logos, Clock clock) {
        this.logos = logos;
        this.stores = stores;
        this.clock = clock;
    }

    record StatusChange(@NotNull StoreStatus status) {
    }

    record Confirmation(@NotBlank @Size(max = 100) String officialName, @NotNull LocalDate confirmedOn) {
    }

    @GetMapping("/queue")
    @Operation(summary = "Stores or food certificates waiting for a decision (the first 100)")
    List<OwnStoreView> queue() {
        return stores.findTop100ByStatusOrFoodCertificateStatusOrderByName(
                        StoreStatus.PENDING, FoodCertificateStatus.PENDING)
                .stream().map(this::view).toList();
    }

    @PutMapping("/{id}/status")
    @Operation(summary = "Approve or suspend a store, after checking identity and bank account")
    OwnStoreView status(@PathVariable UUID id, @Valid @RequestBody StatusChange change,
            @AuthenticationPrincipal Jwt admin) {
        Store store = find(id);
        store.changeStatus(change.status());
        log.info("Admin {} set store {} to {}", admin.getSubject(), id, change.status());
        return view(store);
    }

    @PostMapping("/{id}/food-certificate/verify")
    @Operation(summary = "Record that the municipality confirmed the certificate")
    OwnStoreView verify(@PathVariable UUID id, @Valid @RequestBody Confirmation confirmation,
            @AuthenticationPrincipal Jwt admin) {
        if (confirmation.confirmedOn().isAfter(LocalDate.now(clock))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The confirmation date is in the future.");
        }
        Store store = pending(id);
        store.confirmFoodCertificate(confirmation.officialName().strip(), confirmation.confirmedOn());
        log.info("Admin {} verified the food certificate of store {}", admin.getSubject(), id);
        return view(store);
    }

    @PostMapping("/{id}/food-certificate/reject")
    OwnStoreView reject(@PathVariable UUID id, @AuthenticationPrincipal Jwt admin) {
        Store store = find(id);
        if (store.getFoodCertificateStatus() == FoodCertificateStatus.NONE) {
            throw new ApiException(HttpStatus.CONFLICT, "This store has not sent a certificate.");
        }
        store.rejectFoodCertificate();
        log.info("Admin {} rejected the food certificate of store {}", admin.getSubject(), id);
        return view(store);
    }

    private OwnStoreView view(Store store) {
        UUID logoId = logos.idsFor(List.of(store.getId())).stream()
                .findFirst().map(LogoRef::logoId).orElse(null);
        return OwnStoreView.of(store, logoId);
    }

    private Store pending(UUID id) {
        Store store = find(id);
        if (store.getFoodCertificateStatus() != FoodCertificateStatus.PENDING) {
            throw new ApiException(HttpStatus.CONFLICT, "No certificate is waiting to be checked.");
        }
        return store;
    }

    private Store find(UUID id) {
        return stores.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Store not found"));
    }
}

package za.co.turacomarket.stores.internal;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import za.co.turacomarket.shared.Uploads;
import za.co.turacomarket.stores.Fulfilment;
import za.co.turacomarket.stores.Theme;

@RestController
@RequestMapping("/api/v1/seller")
class SellerController {

    private final SellerService seller;

    SellerController(SellerService seller) {
        this.seller = seller;
    }

    record AgreeRequest(@NotBlank String version) {
    }

    record NewStore(
            @NotBlank String slug,
            @NotBlank @Size(max = 60) String name,
            @NotNull @Size(max = 140) String tagline,
            @NotNull @Valid Fulfilment fulfilment) {
    }

    record StoreDetails(@NotBlank @Size(max = 60) String name, @NotNull @Size(max = 140) String tagline) {
    }

    record FoodCertificate(
            @NotBlank @Size(max = 100) String number,
            @NotBlank @Size(max = 100) String municipality) {
    }

    @GetMapping("/agreement")
    @Operation(summary = "Whether the current seller terms have been accepted")
    SellerAgreements.Status agreement(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token) {
        return seller.agreementStatus(token);
    }

    @PostMapping("/agreement")
    @Operation(summary = "Accept the seller terms")
    SellerAgreements.Status agree(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody AgreeRequest request) {
        return seller.agree(token, request.version());
    }

    @GetMapping("/store")
    @Operation(summary = "My store")
    OwnStoreView store(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token) {
        return seller.mine(token);
    }

    @PostMapping("/store")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Open a store. It stays hidden until approved.")
    OwnStoreView create(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody NewStore request) {
        return seller.create(token, request.slug(), request.name(), request.tagline(), request.fulfilment());
    }

    @PutMapping("/store/details")
    OwnStoreView details(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody StoreDetails request) {
        return seller.describe(token, request.name(), request.tagline());
    }

    @PutMapping("/store/theme")
    OwnStoreView theme(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody Theme theme) {
        return seller.restyle(token, theme);
    }

    @PutMapping(path = "/store/logo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Replace the store logo with a JPEG or PNG")
    OwnStoreView logo(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @RequestParam("file") MultipartFile file) {
        return seller.replaceLogo(token, Uploads.picture(file));
    }

    @PutMapping("/store/fulfilment")
    OwnStoreView fulfilment(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody Fulfilment fulfilment) {
        return seller.deliverFrom(token, fulfilment);
    }

    @PutMapping("/store/food-certificate")
    @Operation(summary = "Send a certificate of acceptability to be checked")
    OwnStoreView foodCertificate(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody FoodCertificate request) {
        return seller.submitFoodCertificate(token, request.number(), request.municipality());
    }
}

package za.co.turacomarket.catalog.internal;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import za.co.turacomarket.shared.PageResult;
import za.co.turacomarket.shared.Uploads;

@RestController
@RequestMapping("/api/v1/seller")
class SellerCatalogController {

    private final SellerCatalogService catalog;

    SellerCatalogController(SellerCatalogService catalog) {
        this.catalog = catalog;
    }

    record NewCategory(UUID parentId, @NotBlank @Size(max = 40) String name) {
    }

    @GetMapping("/categories")
    List<CategoryView> categories(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token) {
        return catalog.categories(token);
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a category, or a subcategory when parentId is given")
    List<CategoryView> addCategory(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody NewCategory request) {
        return catalog.addCategory(token, request.parentId(), request.name());
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeCategory(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable UUID id) {
        catalog.removeCategory(token, id);
    }

    @GetMapping("/products")
    PageResult<SellerProduct> products(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + PageResult.DEFAULT_SIZE) int size) {
        return catalog.list(token, page, size);
    }

    @GetMapping("/products/{id}")
    SellerProduct product(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable UUID id) {
        return catalog.get(token, id);
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    SellerProduct create(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token,
            @Valid @RequestBody ProductDetails details) {
        return catalog.create(token, details);
    }

    @PutMapping("/products/{id}")
    SellerProduct update(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable UUID id,
            @Valid @RequestBody ProductDetails details) {
        return catalog.update(token, id, details);
    }

    @PostMapping(path = "/products/{id}/images", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Add a JPEG or PNG picture to a product")
    SellerProduct addImage(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable UUID id,
            @RequestParam("file") MultipartFile file) {
        return catalog.addImage(token, id, Uploads.picture(file));
    }

    @DeleteMapping("/products/{id}/images/{imageId}")
    SellerProduct removeImage(@Parameter(hidden = true) @AuthenticationPrincipal Jwt token, @PathVariable UUID id,
            @PathVariable UUID imageId) {
        return catalog.removeImage(token, id, imageId);
    }
}

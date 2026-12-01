package za.co.turacomarket.stores.internal;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shared.PageResult;
import za.co.turacomarket.shared.SearchText;
import za.co.turacomarket.shared.Uploads;
import za.co.turacomarket.stores.FoodCertificateStatus;
import za.co.turacomarket.stores.StoreStatus;
import za.co.turacomarket.stores.Theme;

@RestController
@RequestMapping("/api/v1")
@Transactional(readOnly = true)
class PublicStoreController {

    private final StoreRepository stores;

    private final StoreLogoRepository logos;

    PublicStoreController(StoreRepository stores, StoreLogoRepository logos) {
        this.logos = logos;
        this.stores = stores;
    }

    /** Only what the public may see: never the owner, address or contact details. */
    record PublicStore(String slug, String name, String tagline, Theme theme, boolean foodCertificateVerified,
            UUID logoId) {

        static PublicStore of(Store s, UUID logoId) {
            return new PublicStore(s.getSlug(), s.getName(), s.getTagline(), s.getTheme(),
                    s.getFoodCertificateStatus() == FoodCertificateStatus.VERIFIED, logoId);
        }
    }

    @GetMapping("/stores")
    @Operation(summary = "Search stores")
    PageResult<PublicStore> search(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + PageResult.DEFAULT_SIZE) int size) {
        int index = PageResult.index(page);
        Page<Store> found = stores.search(SearchText.containing(q), PageRequest.of(index, PageResult.size(size)));
        return new PageResult<>(views(found.getContent()), index + 1,
                Math.max(found.getTotalPages(), 1), found.getTotalElements());
    }

    @GetMapping("/stores/{slug}")
    PublicStore store(@PathVariable String slug) {
        return stores.findBySlugAndStatus(slug, StoreStatus.ACTIVE)
                .map(store -> views(List.of(store)).getFirst())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Store not found"));
    }

    @GetMapping("/logos/{id}")
    ResponseEntity<byte[]> logo(@PathVariable UUID id) {
        StoreLogo logo = logos.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Picture not found"));
        return Uploads.respond(logo.getContentType(), logo.getData());
    }

    private List<PublicStore> views(List<Store> found) {
        Map<UUID, UUID> logoIds = logos.idsFor(found.stream().map(Store::getId).toList()).stream()
                .collect(Collectors.toMap(LogoRef::storeId, LogoRef::logoId));
        return found.stream().map(s -> PublicStore.of(s, logoIds.get(s.getId()))).toList();
    }
}

package za.co.turacomarket.stores.internal;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shared.PageResult;
import za.co.turacomarket.shared.SearchText;
import za.co.turacomarket.stores.FoodCertificateStatus;
import za.co.turacomarket.stores.StoreStatus;
import za.co.turacomarket.stores.Theme;

@RestController
@RequestMapping("/api/v1/stores")
@Transactional(readOnly = true)
class PublicStoreController {

    private final StoreRepository stores;

    PublicStoreController(StoreRepository stores) {
        this.stores = stores;
    }

    /** Only what the public may see: never the owner, address or contact details. */
    record PublicStore(String slug, String name, String tagline, Theme theme, boolean foodCertificateVerified) {

        static PublicStore of(Store s) {
            return new PublicStore(s.getSlug(), s.getName(), s.getTagline(), s.getTheme(),
                    s.getFoodCertificateStatus() == FoodCertificateStatus.VERIFIED);
        }
    }

    @GetMapping
    @Operation(summary = "Search stores")
    PageResult<PublicStore> search(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + PageResult.DEFAULT_SIZE) int size) {
        int index = PageResult.index(page);
        Page<Store> found = stores.search(SearchText.containing(q), PageRequest.of(index, PageResult.size(size)));
        return new PageResult<>(found.map(PublicStore::of).getContent(), index + 1,
                Math.max(found.getTotalPages(), 1), found.getTotalElements());
    }

    @GetMapping("/{slug}")
    PublicStore store(@PathVariable String slug) {
        return stores.findBySlugAndStatus(slug, StoreStatus.ACTIVE)
                .map(PublicStore::of)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Store not found"));
    }
}

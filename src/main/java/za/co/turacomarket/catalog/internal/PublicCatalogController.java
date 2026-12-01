package za.co.turacomarket.catalog.internal;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.shared.PageResult;

@RestController
@RequestMapping("/api/v1")
class PublicCatalogController {

    /** The number of products on a category page. */
    private static final int PAGE_SIZE = 6;

    private final CatalogService catalog;

    PublicCatalogController(CatalogService catalog) {
        this.catalog = catalog;
    }

    @GetMapping("/stores/{store}/categories")
    List<CategoryView> categories(@PathVariable String store) {
        return catalog.categories(store);
    }

    @GetMapping("/stores/{store}/products")
    @Operation(summary = "A store's products, optionally in one category or subcategory")
    PageResult<PublicProduct> products(@PathVariable String store,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sub,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + PAGE_SIZE) int size) {
        return catalog.list(store, category, sub, page, size);
    }

    @GetMapping("/stores/{store}/products/{product}")
    PublicProduct product(@PathVariable String store, @PathVariable String product) {
        return catalog.product(store, product);
    }

    @GetMapping("/search")
    @Operation(summary = "Search products in every store")
    PageResult<PublicProduct> search(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "" + PAGE_SIZE) int size) {
        return catalog.search(q, page, size);
    }
}

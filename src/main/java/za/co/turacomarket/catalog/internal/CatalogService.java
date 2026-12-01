package za.co.turacomarket.catalog.internal;

import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.catalog.Prices;
import za.co.turacomarket.pricing.Pricing;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shared.PageResult;
import za.co.turacomarket.shared.SearchText;
import za.co.turacomarket.stores.StoreSummary;
import za.co.turacomarket.stores.Stores;

/** What buyers read. Every price returned here already includes the platform fee. */
@Service
@Transactional(readOnly = true)
class CatalogService {

    private static final Sort BY_NAME = Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id"));

    private final ProductRepository products;

    private final CategoryRepository categories;

    private final Stores stores;

    private final ProductImageRepository images;

    private final ReviewRepository reviews;

    private final Pricing pricing;

    private final Clock clock;

    CatalogService(ProductRepository products, CategoryRepository categories, Stores stores, Pricing pricing,
            Clock clock, ProductImageRepository images, ReviewRepository reviews) {
        this.images = images;
        this.reviews = reviews;
        this.products = products;
        this.categories = categories;
        this.stores = stores;
        this.pricing = pricing;
        this.clock = clock;
    }

    List<CategoryView> categories(String storeSlug) {
        return CategoryView.tree(categories.findByStoreIdOrderByPositionAscNameAsc(stores.visible(storeSlug).id()));
    }

    /** A category includes everything in its subcategories. */
    PageResult<PublicProduct> list(String storeSlug, String categorySlug, String subSlug, int page, int size) {
        StoreSummary store = stores.visible(storeSlug);
        int index = PageResult.index(page);
        PageRequest request = PageRequest.of(index, PageResult.size(size), BY_NAME);
        if (categorySlug == null) {
            return page(products.listVisible(store.id(), store.foodCertificateVerified(), request), index,
                    Map.of(store.id(), store));
        }

        List<Category> all = categories.findByStoreIdOrderByPositionAscNameAsc(store.id());
        Category category = find(all, null, categorySlug);
        List<UUID> ids = subSlug == null
                ? Stream.concat(Stream.of(category), all.stream().filter(c -> category.getId().equals(c.getParentId())))
                        .map(Category::getId).toList()
                : List.of(find(all, category.getId(), subSlug).getId());
        return page(products.listVisibleIn(store.id(), ids, store.foodCertificateVerified(), request), index,
                Map.of(store.id(), store));
    }

    PublicProduct product(String storeSlug, String productSlug) {
        StoreSummary store = stores.visible(storeSlug);
        Product product = find(store, productSlug);
        List<PublicProduct.PublicReview> found = reviews.findTop20ByProductIdOrderByCreatedAtDesc(product.getId())
                .stream()
                .map(r -> new PublicProduct.PublicReview(r.getId(), r.getAuthorName(), r.getRating(), r.getBody(),
                        r.isVerifiedBuyer()))
                .toList();
        return views(List.of(product), Map.of(store.id(), store)).getFirst().withReviews(found);
    }

    List<PublicProduct> similar(String storeSlug, String productSlug) {
        StoreSummary store = stores.visible(storeSlug);
        Product product = find(store, productSlug);
        return views(products.similar(store.id(), product.getId(), product.getCategoryId(),
                store.foodCertificateVerified(), Limit.of(3)), Map.of(store.id(), store));
    }

    private Product find(StoreSummary store, String productSlug) {
        return products.findVisible(store.id(), productSlug, store.foodCertificateVerified())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    PageResult<PublicProduct> search(String typed, int page, int size) {
        int index = PageResult.index(page);
        Page<Product> found = products.search(SearchText.containing(typed),
                PageRequest.of(index, PageResult.size(size)));
        Map<UUID, StoreSummary> owners = stores.byIds(
                found.getContent().stream().map(Product::getStoreId).collect(Collectors.toSet()));
        return page(found, index, owners);
    }

    private PageResult<PublicProduct> page(Page<Product> found, int index, Map<UUID, StoreSummary> owners) {
        return new PageResult<>(views(found.getContent(), owners), index + 1, Math.max(found.getTotalPages(), 1),
                found.getTotalElements());
    }

    /** Loads the categories and pictures of all the products at once. */
    private List<PublicProduct> views(List<Product> found, Map<UUID, StoreSummary> owners) {
        Map<UUID, Category> byId = new HashMap<>();
        categories.findAllById(found.stream().map(Product::getCategoryId).collect(Collectors.toSet()))
                .forEach(c -> byId.put(c.getId(), c));
        categories.findAllById(byId.values().stream().map(Category::getParentId).filter(Objects::nonNull)
                        .collect(Collectors.toSet()))
                .forEach(c -> byId.put(c.getId(), c));
        Map<UUID, List<UUID>> pictures = images.placed(found.stream().map(Product::getId).toList()).stream()
                .collect(Collectors.groupingBy(ImageRef::productId,
                        Collectors.mapping(ImageRef::imageId, Collectors.toList())));
        return found.stream()
                .map(p -> view(p, owners.get(p.getStoreId()), byId, pictures.getOrDefault(p.getId(), List.of())))
                .toList();
    }

    private PublicProduct view(Product product, StoreSummary store, Map<UUID, Category> byId, List<UUID> pictures) {
        ProductDetails d = product.details();
        LocalDate today = LocalDate.now(clock);
        boolean special = Prices.specialRuns(d.specialPriceCents(), d.specialEndsOn(), today);
        List<PublicProduct.Option> options = d.options().stream()
                .map(o -> {
                    boolean onSpecial = Prices.specialRuns(o.specialPriceCents(), d.specialEndsOn(), today);
                    return new PublicProduct.Option(o.label(),
                            price(onSpecial ? o.specialPriceCents() : o.priceCents()),
                            onSpecial ? price(o.priceCents()) : null);
                })
                .toList();
        Category own = byId.get(d.categoryId());
        Category top = own.getParentId() == null ? own : byId.get(own.getParentId());
        return new PublicProduct(product.getSlug(), store.slug(), store.name(), top.getSlug(), top.getName(),
                own == top ? null : own.getSlug(), d.name(), d.description(), d.inTheBox(), d.ingredients(),
                d.optionName(), options, price(special ? d.specialPriceCents() : d.priceCents()),
                special ? price(d.priceCents()) : null, d.food(), d.food() && store.foodCertificateVerified(),
                d.stock() > 0, pictures, List.of());
    }

    private long price(long sellerCents) {
        return pricing.buyerPriceCents(sellerCents);
    }

    private static Category find(List<Category> all, UUID parentId, String slug) {
        return all.stream()
                .filter(c -> c.getSlug().equals(slug) && Objects.equals(c.getParentId(), parentId))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
    }
}

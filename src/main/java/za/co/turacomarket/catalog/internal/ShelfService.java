package za.co.turacomarket.catalog.internal;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.catalog.Item;
import za.co.turacomarket.catalog.ItemRef;
import za.co.turacomarket.catalog.Prices;
import za.co.turacomarket.catalog.Shelf;
import za.co.turacomarket.pricing.Pricing;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.stores.StoreSummary;
import za.co.turacomarket.stores.Stores;

@Service
@Transactional
class ShelfService implements Shelf {

    private final ProductRepository products;

    private final CategoryRepository categories;

    private final ProductImageRepository images;

    private final Stores stores;

    private final Pricing pricing;

    private final Clock clock;

    ShelfService(ProductRepository products, CategoryRepository categories, ProductImageRepository images,
            Stores stores, Pricing pricing, Clock clock) {
        this.products = products;
        this.categories = categories;
        this.images = images;
        this.stores = stores;
        this.pricing = pricing;
        this.clock = clock;
    }

    @Override
    @Transactional(readOnly = true)
    public Item find(String storeSlug, String productSlug, String option) {
        StoreSummary store = stores.visible(storeSlug);
        Product product = products.findByStoreIdAndSlug(store.id(), productSlug)
                .orElseThrow(ShelfService::notFound);
        Item item = items(List.of(new ItemRef(product.getId(), option)), List.of(product))
                .values().iterator().next();
        if (!item.available()) {
            throw notFound();
        }
        return item;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<ItemRef, Item> find(Collection<ItemRef> refs) {
        return items(refs, products.findAllById(refs.stream().map(ItemRef::productId).distinct().toList()));
    }

    @Override
    public boolean take(ItemRef ref, int quantity) {
        return products.takeStock(ref.productId(), quantity) == 1;
    }

    @Override
    public void putBack(ItemRef ref, int quantity) {
        products.returnStock(ref.productId(), quantity);
    }

    private Map<ItemRef, Item> items(Collection<ItemRef> refs, List<Product> found) {
        Map<UUID, Product> byId = found.stream().collect(Collectors.toMap(Product::getId, Function.identity()));
        Map<UUID, StoreSummary> owners =
                stores.byIds(found.stream().map(Product::getStoreId).collect(Collectors.toSet()));
        Map<UUID, String> slugs = categories
                .findAllById(found.stream().map(Product::getCategoryId).collect(Collectors.toSet()))
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getSlug));
        Map<UUID, UUID> firstPicture = new HashMap<>();
        // Pictures come in order, so the first one seen for a product is its main one.
        images.placed(byId.keySet()).forEach(i -> firstPicture.putIfAbsent(i.productId(), i.imageId()));

        LocalDate today = LocalDate.now(clock);
        Map<ItemRef, Item> result = new HashMap<>();
        for (ItemRef ref : refs) {
            Product product = byId.get(ref.productId());
            if (product == null) {
                continue;
            }
            ProductDetails d = product.details();
            StoreSummary store = owners.get(product.getStoreId());
            ProductOption option = d.options().stream()
                    .filter(o -> o.label().equals(ref.option()))
                    .findFirst().orElse(null);
            // A product with options must be bought as one of them.
            boolean optionExists = d.options().isEmpty() ? ref.option().isEmpty() : option != null;
            long full = option == null ? d.priceCents() : option.priceCents();
            Long special = option == null ? d.specialPriceCents() : option.specialPriceCents();
            long current = Prices.specialRuns(special, d.specialEndsOn(), today) ? special : full;
            boolean available = optionExists && d.published() && store.visible()
                    && (!d.food() || store.foodCertificateVerified());
            result.put(ref, new Item(product.getId(), ref.option(), store.id(), store.slug(), store.name(),
                    store.freeDeliveryOverCents(), product.getSlug(), d.name(),
                    slugs.getOrDefault(product.getCategoryId(), ""), firstPicture.get(product.getId()),
                    pricing.buyerPriceCents(current), current, d.stock(), available));
        }
        return result;
    }

    private static ApiException notFound() {
        return new ApiException(HttpStatus.NOT_FOUND, "That item is not available.");
    }
}

package za.co.turacomarket.catalog.internal;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.pricing.Pricing;
import za.co.turacomarket.shared.ApiException;
import za.co.turacomarket.shared.ImageUpload;
import za.co.turacomarket.shared.PageResult;
import za.co.turacomarket.shared.Slugs;
import za.co.turacomarket.stores.Stores;

/**
 * A seller's own catalogue. The store always comes from the token, never from the
 * request, so one seller cannot touch another's products.
 */
@Service
@Transactional
class SellerCatalogService {

    private static final int MAX_IMAGES = 6;

    private final ProductRepository products;

    private final CategoryRepository categories;

    private final Stores stores;

    private final Pricing pricing;

    private final ProductImageRepository images;

    SellerCatalogService(ProductRepository products, CategoryRepository categories, Stores stores, Pricing pricing,
            ProductImageRepository images) {
        this.images = images;
        this.products = products;
        this.categories = categories;
        this.stores = stores;
        this.pricing = pricing;
    }

    List<CategoryView> categories(Jwt token) {
        return tree(stores.sellingAs(token).id());
    }

    List<CategoryView> addCategory(Jwt token, UUID parentId, String name) {
        UUID storeId = stores.sellingAs(token).id();
        if (parentId != null && category(parentId, storeId).getParentId() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "A subcategory cannot have its own subcategories.");
        }
        List<Category> all = categories.findByStoreIdOrderByPositionAscNameAsc(storeId);
        if (all.size() >= 200) {
            throw new ApiException(HttpStatus.CONFLICT, "A store can have up to 200 categories.");
        }
        String slug = slugFor(name);
        if (all.stream().anyMatch(c -> c.getSlug().equals(slug)
                && java.util.Objects.equals(c.getParentId(), parentId))) {
            throw new ApiException(HttpStatus.CONFLICT, "You already have that category.");
        }
        // "p" is where product pages live: /store/p/product.
        if (parentId == null && slug.equals("p")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Choose a longer category name.");
        }
        categories.save(new Category(storeId, parentId, slug, name.strip(), all.size()));
        return tree(storeId);
    }

    void removeCategory(Jwt token, UUID id) {
        Category category = category(id, stores.sellingAs(token).id());
        if (categories.existsByParentId(id) || products.existsByCategoryId(id)) {
            throw new ApiException(HttpStatus.CONFLICT, "Move its products and subcategories first.");
        }
        categories.delete(category);
    }

    PageResult<SellerProduct> list(Jwt token, int page, int size) {
        UUID storeId = stores.sellingAs(token).id();
        int index = PageResult.index(page);
        Page<Product> found = products.findByStoreId(storeId,
                PageRequest.of(index, PageResult.size(size), Sort.by("name", "id")));
        return new PageResult<>(found.map(this::view).getContent(), index + 1,
                Math.max(found.getTotalPages(), 1), found.getTotalElements());
    }

    SellerProduct get(Jwt token, UUID id) {
        return view(product(id, stores.sellingAs(token).id()));
    }

    SellerProduct create(Jwt token, ProductDetails details) {
        UUID storeId = stores.sellingAs(token).id();
        check(details, storeId);
        String base = slugFor(details.name());
        String slug = base;
        for (int n = 2; products.existsByStoreIdAndSlug(storeId, slug); n++) {
            slug = base + "-" + n;
        }
        Product product = new Product(storeId, slug);
        product.apply(details);
        return view(products.save(product));
    }

    SellerProduct update(Jwt token, UUID id, ProductDetails details) {
        UUID storeId = stores.sellingAs(token).id();
        Product product = product(id, storeId);
        check(details, storeId);
        product.apply(details);
        return view(product);
    }

    SellerProduct addImage(Jwt token, UUID id, ImageUpload picture) {
        Product product = product(id, stores.sellingAs(token).id());
        List<ImageRef> placed = images.placed(List.of(id));
        if (placed.size() >= MAX_IMAGES) {
            throw new ApiException(HttpStatus.CONFLICT, "A product can have up to " + MAX_IMAGES + " pictures.");
        }
        int next = placed.stream().mapToInt(ImageRef::position).max().orElse(-1) + 1;
        images.save(new ProductImage(id, next, picture.contentType(), picture.data()));
        return view(product);
    }

    SellerProduct removeImage(Jwt token, UUID id, UUID imageId) {
        Product product = product(id, stores.sellingAs(token).id());
        images.delete(images.findByIdAndProductId(imageId, id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Picture not found")));
        return view(product);
    }

    private void check(ProductDetails details, UUID storeId) {
        String problem = details.problem();
        if (problem != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, problem);
        }
        category(details.categoryId(), storeId);
    }

    private SellerProduct view(Product product) {
        ProductDetails d = product.details();
        return new SellerProduct(product.getId(), product.getSlug(), d, pricing.buyerPriceCents(d.priceCents()),
                d.specialPriceCents() == null ? null : pricing.buyerPriceCents(d.specialPriceCents()),
                images.placed(List.of(product.getId())).stream().map(ImageRef::imageId).toList());
    }

    private List<CategoryView> tree(UUID storeId) {
        return CategoryView.tree(categories.findByStoreIdOrderByPositionAscNameAsc(storeId));
    }

    private Category category(UUID id, UUID storeId) {
        return categories.findByIdAndStoreId(id, storeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
    }

    private Product product(UUID id, UUID storeId) {
        return products.findByIdAndStoreId(id, storeId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private static String slugFor(String name) {
        String slug = Slugs.from(name);
        if (slug.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "The name needs letters or numbers.");
        }
        return slug;
    }
}

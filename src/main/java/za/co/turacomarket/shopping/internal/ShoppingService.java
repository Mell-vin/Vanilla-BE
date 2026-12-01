package za.co.turacomarket.shopping.internal;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.catalog.Item;
import za.co.turacomarket.catalog.ItemRef;
import za.co.turacomarket.catalog.Shelf;
import za.co.turacomarket.identity.UserAccounts;
import za.co.turacomarket.shared.ApiException;

/** The owner of a cart or wishlist always comes from the token, never from the request. */
@Service
@Transactional
class ShoppingService {

    private static final int MAX_CART_LINES = 50;

    private static final int MAX_WISHES = 200;

    private final CartRepository cart;

    private final WishlistRepository wishlist;

    private final BasketService baskets;

    private final Shelf shelf;

    private final UserAccounts accounts;

    private final Clock clock;

    ShoppingService(CartRepository cart, WishlistRepository wishlist, BasketService baskets, Shelf shelf,
            UserAccounts accounts, Clock clock) {
        this.cart = cart;
        this.wishlist = wishlist;
        this.baskets = baskets;
        this.shelf = shelf;
        this.accounts = accounts;
        this.clock = clock;
    }

    ShoppingView view(Jwt token) {
        return view(user(token));
    }

    ShoppingView addToCart(Jwt token, ItemChoice choice, int quantity) {
        UUID userId = user(token);
        put(userId, ref(choice), quantity);
        return view(userId);
    }

    ShoppingView changeQuantity(Jwt token, ItemChoice choice, int quantity) {
        UUID userId = user(token);
        CartItem entry = cartEntry(userId, choice);
        entry.change(quantity);
        return view(userId);
    }

    ShoppingView removeFromCart(Jwt token, ItemChoice choice) {
        UUID userId = user(token);
        cart.delete(cartEntry(userId, choice));
        return view(userId);
    }

    ShoppingView save(Jwt token, ItemChoice choice) {
        UUID userId = user(token);
        ItemRef ref = ref(choice);
        if (wishlist.findByUserIdAndProductIdAndOptionLabel(userId, ref.productId(), ref.option()).isEmpty()) {
            if (wishlist.countByUserId(userId) >= MAX_WISHES) {
                throw new ApiException(HttpStatus.CONFLICT, "Your wishlist is full. Remove something first.");
            }
            wishlist.save(new WishlistItem(userId, ref, clock.instant()));
        }
        return view(userId);
    }

    ShoppingView unsave(Jwt token, ItemChoice choice) {
        UUID userId = user(token);
        wishlist.delete(wish(userId, choice));
        return view(userId);
    }

    ShoppingView moveToCart(Jwt token, ItemChoice choice) {
        UUID userId = user(token);
        WishlistItem wish = wish(userId, choice);
        // Refuses an item that can no longer be bought, and leaves it on the wishlist.
        put(userId, ref(choice), 1);
        wishlist.delete(wish);
        return view(userId);
    }

    private void put(UUID userId, ItemRef ref, int quantity) {
        cart.findByUserIdAndProductIdAndOptionLabel(userId, ref.productId(), ref.option())
                .ifPresentOrElse(
                        entry -> entry.change(entry.getQuantity() + quantity),
                        () -> {
                            if (cart.countByUserId(userId) >= MAX_CART_LINES) {
                                throw new ApiException(HttpStatus.CONFLICT,
                                        "Your cart is full. Remove something first.");
                            }
                            cart.save(new CartItem(userId, ref, quantity, clock.instant()));
                        });
    }

    /** An item being chosen now: it must be on sale. */
    private ItemRef ref(ItemChoice choice) {
        Item item = shelf.find(choice.storeSlug(), choice.productSlug(), choice.optionOrEmpty());
        return new ItemRef(item.productId(), item.option());
    }

    private CartItem cartEntry(UUID userId, ItemChoice choice) {
        List<CartItem> entries = cart.findByUserIdOrderByAddedAtAscIdAsc(userId);
        return match(entries, CartItem::ref, choice);
    }

    private WishlistItem wish(UUID userId, ItemChoice choice) {
        List<WishlistItem> entries = wishlist.findByUserIdOrderByAddedAtAscIdAsc(userId);
        return match(entries, WishlistItem::ref, choice);
    }

    /** Finds a saved entry even when its product can no longer be bought. */
    private <T> T match(List<T> entries, java.util.function.Function<T, ItemRef> ref, ItemChoice choice) {
        Map<ItemRef, Item> items = shelf.find(entries.stream().map(ref).toList());
        return entries.stream()
                .filter(entry -> {
                    Item item = items.get(ref.apply(entry));
                    return item != null && item.storeSlug().equals(choice.storeSlug())
                            && item.productSlug().equals(choice.productSlug())
                            && Objects.equals(item.option(), choice.optionOrEmpty());
                })
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "That item is no longer in your list."));
    }

    private ShoppingView view(UUID userId) {
        List<WishlistItem> saved = wishlist.findByUserIdOrderByAddedAtAscIdAsc(userId);
        Map<ItemRef, Item> items = shelf.find(saved.stream().map(WishlistItem::ref).toList());
        List<ShoppingView.Entry> wishes = saved.stream()
                .map(w -> items.get(w.ref()))
                .filter(Objects::nonNull)
                .map(item -> ShoppingView.Entry.of(item, 0, item.available() ? null : "No longer available."))
                .toList();
        return new ShoppingView(ShoppingView.cart(baskets.of(userId)), wishes);
    }

    private UUID user(Jwt token) {
        return accounts.signedIn(token).id();
    }
}

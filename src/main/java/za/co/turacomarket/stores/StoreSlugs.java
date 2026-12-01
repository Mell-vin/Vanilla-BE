package za.co.turacomarket.stores;

import java.util.Set;

import za.co.turacomarket.shared.Slugs;

/** Rules for store addresses. Keep in step with the website. */
public final class StoreSlugs {

    /** Addresses that would collide with the website's own pages. */
    private static final Set<String> RESERVED = Set.of(
            "account", "admin", "api", "cart", "checkout", "help", "legal", "orders",
            "search", "sell", "seller", "sign-in", "sign-out", "wishlist");

    private StoreSlugs() {
    }

    /** What is wrong with the address, or null when it can be used. */
    public static String problem(String slug) {
        if (slug == null || slug.length() < 3) {
            return "Use at least 3 letters or numbers.";
        }
        if (!slug.equals(Slugs.from(slug))) {
            return "Use up to 40 lowercase letters, numbers and dashes.";
        }
        if (RESERVED.contains(slug)) {
            return "That address is used by Turaco Market. Choose another.";
        }
        return null;
    }
}

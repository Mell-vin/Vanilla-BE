package za.co.turacomarket.shopping.internal;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import za.co.turacomarket.catalog.Item;
import za.co.turacomarket.catalog.ItemRef;
import za.co.turacomarket.catalog.Shelf;
import za.co.turacomarket.shopping.Basket;
import za.co.turacomarket.shopping.Baskets;
import za.co.turacomarket.shopping.DeliveryFees;

@Service
@Transactional
class BasketService implements Baskets {

    private final CartRepository cart;

    private final Shelf shelf;

    private final DeliveryProperties delivery;

    BasketService(CartRepository cart, Shelf shelf, DeliveryProperties delivery) {
        this.cart = cart;
        this.shelf = shelf;
        this.delivery = delivery;
    }

    @Override
    @Transactional(readOnly = true)
    public Basket of(UUID userId) {
        List<CartItem> saved = cart.findByUserIdOrderByAddedAtAscIdAsc(userId);
        Map<ItemRef, Item> items = shelf.find(saved.stream().map(CartItem::ref).toList());
        // Stock is counted per product, so options of one product share it.
        Map<UUID, Integer> wanted = new LinkedHashMap<>();
        saved.forEach(s -> wanted.merge(s.ref().productId(), s.getQuantity(), Integer::sum));

        Map<UUID, List<Basket.Line>> byStore = new LinkedHashMap<>();
        for (CartItem entry : saved) {
            Item item = items.get(entry.ref());
            if (item != null) {
                byStore.computeIfAbsent(item.storeId(), id -> new ArrayList<>())
                        .add(new Basket.Line(item, entry.getQuantity(), problem(item, wanted.get(item.productId()))));
            }
        }

        List<Basket.Parcel> parcels = byStore.values().stream().map(this::parcel).toList();
        return new Basket(parcels,
                parcels.stream().mapToLong(Basket.Parcel::itemsCents).sum(),
                parcels.stream().mapToLong(Basket.Parcel::deliveryCents).sum());
    }

    @Override
    public void remove(UUID userId, Collection<ItemRef> bought) {
        cart.deleteAll(cart.findByUserIdOrderByAddedAtAscIdAsc(userId).stream()
                .filter(entry -> bought.contains(entry.ref()))
                .toList());
    }

    private Basket.Parcel parcel(List<Basket.Line> lines) {
        Item first = lines.getFirst().item();
        long items = lines.stream()
                .filter(l -> l.item().available())
                .mapToLong(l -> l.item().priceCents() * l.quantity())
                .sum();
        boolean free = DeliveryFees.free(items, first.freeDeliveryOverCents());
        // Nothing to send means nothing to charge.
        long fee = items == 0 ? 0 : delivery.flatFeeCents();
        return new Basket.Parcel(first.storeId(), first.storeSlug(), first.storeName(), lines, items,
                free ? 0 : fee, free ? fee : 0);
    }

    private static String problem(Item item, int wanted) {
        if (!item.available()) {
            return "No longer available. Remove it to check out.";
        }
        if (item.stock() == 0) {
            return "Out of stock. Remove it to check out.";
        }
        if (wanted > item.stock()) {
            return "Only " + item.stock() + " left. Lower the quantity.";
        }
        return null;
    }
}

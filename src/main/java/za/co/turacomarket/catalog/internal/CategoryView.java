package za.co.turacomarket.catalog.internal;

import java.util.List;
import java.util.UUID;

record CategoryView(UUID id, String slug, String name, List<CategoryView> subcategories) {

    /** The input is already in display order. */
    static List<CategoryView> tree(List<Category> all) {
        return all.stream()
                .filter(c -> c.getParentId() == null)
                .map(top -> new CategoryView(top.getId(), top.getSlug(), top.getName(), all.stream()
                        .filter(c -> top.getId().equals(c.getParentId()))
                        .map(sub -> new CategoryView(sub.getId(), sub.getSlug(), sub.getName(), List.of()))
                        .toList()))
                .toList();
    }
}

package za.co.turacomarket.shopping.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface WishlistRepository extends JpaRepository<WishlistItem, UUID> {

    List<WishlistItem> findByUserIdOrderByAddedAtAscIdAsc(UUID userId);

    Optional<WishlistItem> findByUserIdAndProductIdAndOptionLabel(UUID userId, UUID productId, String optionLabel);

    long countByUserId(UUID userId);
}

package za.co.turacomarket.shopping.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface CartRepository extends JpaRepository<CartItem, UUID> {

    List<CartItem> findByUserIdOrderByAddedAtAscIdAsc(UUID userId);

    Optional<CartItem> findByUserIdAndProductIdAndOptionLabel(UUID userId, UUID productId, String optionLabel);

    long countByUserId(UUID userId);
}

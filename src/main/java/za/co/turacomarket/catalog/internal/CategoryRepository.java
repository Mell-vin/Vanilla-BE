package za.co.turacomarket.catalog.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findByStoreIdOrderByPositionAscNameAsc(UUID storeId);

    Optional<Category> findByIdAndStoreId(UUID id, UUID storeId);

    boolean existsByParentId(UUID parentId);
}

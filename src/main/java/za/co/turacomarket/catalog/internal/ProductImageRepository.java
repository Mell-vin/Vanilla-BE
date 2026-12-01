package za.co.turacomarket.catalog.internal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductImageRepository extends JpaRepository<ProductImage, UUID> {

    @Query("""
            select new za.co.turacomarket.catalog.internal.ImageRef(i.productId, i.id, i.position)
            from ProductImage i where i.productId in :productIds
            order by i.position, i.id
            """)
    List<ImageRef> placed(@Param("productIds") Collection<UUID> productIds);

    Optional<ProductImage> findByIdAndProductId(UUID id, UUID productId);
}

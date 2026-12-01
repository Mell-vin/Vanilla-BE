package za.co.turacomarket.stores.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import za.co.turacomarket.stores.FoodCertificateStatus;
import za.co.turacomarket.stores.StoreStatus;

public interface StoreRepository extends JpaRepository<Store, UUID> {

    Optional<Store> findBySlugAndStatus(String slug, StoreStatus status);

    Optional<Store> findByOwnerId(UUID ownerId);

    boolean existsBySlug(String slug);

    boolean existsByOwnerId(UUID ownerId);

    List<Store> findTop100ByStatusOrFoodCertificateStatusOrderByName(
            StoreStatus status, FoodCertificateStatus foodCertificateStatus);

    /** The pattern comes from {@code SearchText.containing}. */
    @Query("""
            select s from Store s
            where s.status = za.co.turacomarket.stores.StoreStatus.ACTIVE
              and (lower(s.name) like :pattern escape '!' or lower(s.tagline) like :pattern escape '!')
            order by s.name, s.id
            """)
    Page<Store> search(@Param("pattern") String pattern, Pageable page);
}

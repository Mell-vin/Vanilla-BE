package za.co.turacomarket.catalog.internal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    boolean existsByStoreIdAndSlug(UUID storeId, String slug);

    Optional<Product> findByStoreIdAndSlug(UUID storeId, String slug);

    /** Takes stock only if there is enough, in one step. Returns 0 when there is not. */
    @Modifying
    @Query("update Product p set p.stock = p.stock - :quantity where p.id = :id and p.stock >= :quantity")
    int takeStock(@Param("id") UUID id, @Param("quantity") int quantity);

    @Modifying
    @Query("update Product p set p.stock = p.stock + :quantity where p.id = :id")
    int returnStock(@Param("id") UUID id, @Param("quantity") int quantity);

    boolean existsByCategoryId(UUID categoryId);

    Optional<Product> findByIdAndStoreId(UUID id, UUID storeId);

    Page<Product> findByStoreId(UUID storeId, Pageable page);

    /** Food only shows once the store's certificate has been verified. */
    @Query("""
            select p from Product p
            where p.storeId = :storeId and p.slug = :slug and p.published = true
              and (p.food = false or :foodAllowed = true)
            """)
    Optional<Product> findVisible(@Param("storeId") UUID storeId, @Param("slug") String slug,
            @Param("foodAllowed") boolean foodAllowed);

    /** Other products in the same store, those in the same category first. */
    @Query("""
            select p from Product p
            where p.storeId = :storeId and p.id <> :productId and p.published = true
              and (p.food = false or :foodAllowed = true)
            order by case when p.categoryId = :categoryId then 0 else 1 end, p.name, p.id
            """)
    List<Product> similar(@Param("storeId") UUID storeId, @Param("productId") UUID productId,
            @Param("categoryId") UUID categoryId, @Param("foodAllowed") boolean foodAllowed, Limit limit);

    @Query("""
            select p from Product p
            where p.storeId = :storeId and p.published = true and (p.food = false or :foodAllowed = true)
            """)
    Page<Product> listVisible(@Param("storeId") UUID storeId, @Param("foodAllowed") boolean foodAllowed,
            Pageable page);

    @Query("""
            select p from Product p
            where p.storeId = :storeId and p.categoryId in :categoryIds
              and p.published = true and (p.food = false or :foodAllowed = true)
            """)
    Page<Product> listVisibleIn(@Param("storeId") UUID storeId, @Param("categoryIds") Collection<UUID> categoryIds,
            @Param("foodAllowed") boolean foodAllowed, Pageable page);

    /**
     * Search across every visible store. This is SQL because it filters on the store
     * table, which belongs to the stores module. The pattern comes from
     * {@code SearchText.containing}.
     */
    @Query(value = """
            SELECT p.* FROM product p JOIN store s ON s.id = p.store_id
            WHERE s.status = 'ACTIVE' AND p.published
              AND (NOT p.food OR s.food_certificate_status = 'VERIFIED')
              AND (lower(p.name) LIKE :pattern ESCAPE '!'
                OR lower(p.description) LIKE :pattern ESCAPE '!'
                OR lower(s.name) LIKE :pattern ESCAPE '!')
            ORDER BY p.created_at DESC, p.id
            """,
            countQuery = """
            SELECT count(*) FROM product p JOIN store s ON s.id = p.store_id
            WHERE s.status = 'ACTIVE' AND p.published
              AND (NOT p.food OR s.food_certificate_status = 'VERIFIED')
              AND (lower(p.name) LIKE :pattern ESCAPE '!'
                OR lower(p.description) LIKE :pattern ESCAPE '!'
                OR lower(s.name) LIKE :pattern ESCAPE '!')
            """,
            nativeQuery = true)
    Page<Product> search(@Param("pattern") String pattern, Pageable page);
}

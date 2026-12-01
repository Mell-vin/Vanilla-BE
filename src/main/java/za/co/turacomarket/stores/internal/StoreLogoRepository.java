package za.co.turacomarket.stores.internal;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StoreLogoRepository extends JpaRepository<StoreLogo, UUID> {

    @Query("""
            select new za.co.turacomarket.stores.internal.LogoRef(l.storeId, l.id)
            from StoreLogo l where l.storeId in :storeIds
            """)
    List<LogoRef> idsFor(@Param("storeIds") Collection<UUID> storeIds);

    @Modifying
    @Query("delete from StoreLogo l where l.storeId = :storeId")
    void removeFor(@Param("storeId") UUID storeId);
}

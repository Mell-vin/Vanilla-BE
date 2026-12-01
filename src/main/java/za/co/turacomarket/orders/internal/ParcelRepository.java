package za.co.turacomarket.orders.internal;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import za.co.turacomarket.orders.ParcelStatus;

interface ParcelRepository extends JpaRepository<Parcel, UUID> {

    /** A seller only ever sees parcels that were paid for. */
    @Query(value = """
            select p from Parcel p join p.customerOrder o
            where p.storeId = :storeId and o.paidAt is not null
            order by o.paidAt desc, p.id
            """,
            countQuery = """
            select count(p) from Parcel p join p.customerOrder o
            where p.storeId = :storeId and o.paidAt is not null
            """)
    Page<Parcel> paidFor(@Param("storeId") UUID storeId, Pageable page);

    Optional<Parcel> findByIdAndStoreId(UUID id, UUID storeId);

    @Query("""
            select p from Parcel p join p.customerOrder o
            where p.status in :statuses
            order by o.paidAt, p.id
            """)
    List<Parcel> inStatus(@Param("statuses") Collection<ParcelStatus> statuses, Pageable page);

    @Query("select p.id from Parcel p where p.status = :status and p.releaseAt <= :now")
    List<UUID> idsDueForRelease(@Param("status") ParcelStatus status, @Param("now") Instant now);
}

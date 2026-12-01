package za.co.turacomarket.orders.internal;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface OrderRepository extends JpaRepository<CustomerOrder, UUID> {

    Page<CustomerOrder> findByBuyerIdOrderByPlacedAtDescIdAsc(UUID buyerId, Pageable page);

    Optional<CustomerOrder> findByNumberAndBuyerId(String number, UUID buyerId);

    List<CustomerOrder> findByBuyerIdAndStatus(UUID buyerId, OrderStatus status);

    @Query("select o.id from CustomerOrder o where o.status = :status and o.payBy < :now")
    List<UUID> idsPastDue(@Param("status") OrderStatus status, @Param("now") Instant now);

    @Query(value = "SELECT nextval('order_number')", nativeQuery = true)
    long nextNumber();

    /** Makes one buyer's checkouts wait for each other until the transaction ends. */
    @Query(value = "SELECT CAST(pg_advisory_xact_lock(hashtext(:buyer)) AS text)", nativeQuery = true)
    String lockCheckout(@Param("buyer") String buyer);
}

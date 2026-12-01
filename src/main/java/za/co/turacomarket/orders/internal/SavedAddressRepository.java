package za.co.turacomarket.orders.internal;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

interface SavedAddressRepository extends JpaRepository<SavedAddress, UUID> {
}

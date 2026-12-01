package za.co.turacomarket.stores.internal;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SellerAgreementRepository extends JpaRepository<SellerAgreement, UUID> {

    Optional<SellerAgreement> findByUserIdAndTermsVersion(UUID userId, String termsVersion);
}

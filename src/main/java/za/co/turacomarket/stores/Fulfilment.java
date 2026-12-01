package za.co.turacomarket.stores;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Where the courier collects, and the seller's delivery offer. Never shown to the public. */
@Embeddable
public record Fulfilment(
        @Column(name = "collection_street") @NotBlank @Size(max = 200) String street,
        @Column(name = "collection_suburb") @NotBlank @Size(max = 100) String suburb,
        @Column(name = "collection_city") @NotBlank @Size(max = 100) String city,
        @Column(name = "collection_postal_code") @NotBlank @Pattern(regexp = "[0-9]{4}") String postalCode,
        @Column(name = "contact_name") @NotBlank @Size(max = 100) String contactName,
        @Column(name = "contact_mobile") @NotBlank @Pattern(regexp = "\\+?[0-9 ]{9,16}") String contactMobile,
        @Column(name = "contact_email") @NotBlank @Email @Size(max = 254) String contactEmail,
        @Column(name = "free_delivery_over_cents") @Positive Long freeDeliveryOverCents) {
}

package za.co.turacomarket.orders.internal;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Where to deliver, and who to ask for. */
@Embeddable
public record DeliveryAddress(
        @Column(name = "recipient_name", nullable = false) @NotBlank @Size(max = 100) String recipientName,
        @Column(name = "recipient_mobile", nullable = false) @NotBlank
        @Pattern(regexp = "\\+?[0-9 ]{9,16}", message = "Use digits and spaces") String recipientMobile,
        @Column(nullable = false) @NotBlank @Size(max = 200) String street,
        @Column(nullable = false) @NotBlank @Size(max = 100) String suburb,
        @Column(nullable = false) @NotBlank @Size(max = 100) String city,
        @Column(name = "postal_code", nullable = false) @NotBlank
        @Pattern(regexp = "[0-9]{4}", message = "Use 4 digits") String postalCode) {
}

package za.co.turacomarket.shopping.internal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record ItemChoice(
        @NotBlank @Size(max = 100) String storeSlug,
        @NotBlank @Size(max = 140) String productSlug,
        @Size(max = 60) String option) {

    String optionOrEmpty() {
        return option == null ? "" : option;
    }
}

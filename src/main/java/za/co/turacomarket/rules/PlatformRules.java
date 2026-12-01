package za.co.turacomarket.rules;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.validation.annotation.Validated;

/** {@code turaco.rules} in application.yaml. A null value has not been decided yet. */
@Validated
@ConfigurationProperties("turaco.rules")
public record PlatformRules(
        @NotBlank String termsVersion,
        @DefaultValue("18") @Min(18) int minimumSellerAge,
        @DefaultValue("3") @Min(1) int autoReleaseDays,
        @Positive Long registrationThresholdRand,
        @Positive Integer dispatchDays,
        @Positive Integer changeOfMindReturnDays,
        @Positive Integer faultyReturnDays,
        String vatTreatment,
        @Email String supportEmail,
        String informationOfficer) {

    /** The names of the settings still to be decided. */
    public List<String> undecided() {
        List<String> missing = new ArrayList<>();
        add(missing, "registration-threshold-rand", registrationThresholdRand);
        add(missing, "dispatch-days", dispatchDays);
        add(missing, "change-of-mind-return-days", changeOfMindReturnDays);
        add(missing, "faulty-return-days", faultyReturnDays);
        add(missing, "vat-treatment", vatTreatment);
        add(missing, "support-email", supportEmail);
        add(missing, "information-officer", informationOfficer);
        return missing;
    }

    private static void add(List<String> missing, String name, Object value) {
        if (value == null || value.toString().isBlank()) {
            missing.add(name);
        }
    }
}

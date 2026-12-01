package za.co.turacomarket.rules.internal;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import za.co.turacomarket.pricing.CommissionCalculator;
import za.co.turacomarket.pricing.Pricing;
import za.co.turacomarket.rules.PlatformRules;

@RestController
@RequestMapping("/api/v1/settings")
class SettingsController {

    private final PlatformRules rules;

    private final Pricing pricing;

    SettingsController(PlatformRules rules, Pricing pricing) {
        this.rules = rules;
        this.pricing = pricing;
    }

    record Settings(PlatformRules rules, List<CommissionCalculator.Band> feeBands) {
    }

    @GetMapping
    @Operation(summary = "The rules and fee bands the website shows")
    Settings settings() {
        return new Settings(rules, pricing.bands());
    }
}

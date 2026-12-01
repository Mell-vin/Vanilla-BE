package za.co.turacomarket.rules.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import za.co.turacomarket.rules.PlatformRules;

@Component
class UndecidedRulesWarning {

    private static final Logger log = LoggerFactory.getLogger(UndecidedRulesWarning.class);

    private final PlatformRules rules;

    UndecidedRulesWarning(PlatformRules rules) {
        this.rules = rules;
    }

    @EventListener(ApplicationReadyEvent.class)
    void warn() {
        if (!rules.undecided().isEmpty()) {
            log.warn("Decide these turaco.rules settings before launch: {}", String.join(", ", rules.undecided()));
        }
    }
}

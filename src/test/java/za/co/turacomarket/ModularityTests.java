package za.co.turacomarket;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

/** Fails when modules form a cycle or reach into each other's internal packages. */
class ModularityTests {

    @Test
    void modulesRespectTheirBoundaries() {
        ApplicationModules.of(TuracoApplication.class).verify();
    }
}

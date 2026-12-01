package za.co.turacomarket.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {

    /** South African time, so a special "ending today" ends at local midnight. */
    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Africa/Johannesburg"));
    }
}

package bg.tu.pharmacy.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.time.ZoneId;

@Configuration
public class ClockConfig {

    /** All pharmacies are in Bulgaria, so "open now" is decided in Sofia time. */
    @Bean
    Clock clock() {
        return Clock.system(ZoneId.of("Europe/Sofia"));
    }
}

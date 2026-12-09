package bg.tu.pharmacy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PharmacyPricesApplication {

    public static void main(String[] args) {
        SpringApplication.run(PharmacyPricesApplication.class, args);
    }
}

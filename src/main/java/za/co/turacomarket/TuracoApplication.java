package za.co.turacomarket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class TuracoApplication {

    public static void main(String[] args) {
        SpringApplication.run(TuracoApplication.class, args);
    }
}

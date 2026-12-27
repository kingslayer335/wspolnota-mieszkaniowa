package org.example.commonwealth;

import org.example.commonwealth.service.UserService;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan("org.example.commonwealth.config")

public class CommonwealthApplication {
    public static void main(String[] args) {
        SpringApplication.run(CommonwealthApplication.class, args);
    }
}

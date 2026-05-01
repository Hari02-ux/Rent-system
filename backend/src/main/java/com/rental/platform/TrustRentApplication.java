package com.rental.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TrustRentApplication {

    public static void main(String[] args) {
        SpringApplication.run(TrustRentApplication.class, args);
    }
}

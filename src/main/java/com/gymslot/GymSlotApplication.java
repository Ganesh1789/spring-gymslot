package com.gymslot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class GymSlotApplication {
    public static void main(String[] args) {
        SpringApplication.run(GymSlotApplication.class, args);
    }
}
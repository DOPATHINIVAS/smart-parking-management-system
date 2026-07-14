package com.spms;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartParkingManagementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartParkingManagementSystemApplication.class, args);
    }
}

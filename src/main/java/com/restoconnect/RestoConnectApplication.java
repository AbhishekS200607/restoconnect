package com.restoconnect;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableConfigurationProperties
@ComponentScan(basePackages = "com.restoconnect")
public class RestoConnectApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestoConnectApplication.class, args);
    }
}
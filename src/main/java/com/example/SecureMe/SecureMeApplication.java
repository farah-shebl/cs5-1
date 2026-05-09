package com.example.SecureMe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class SecureMeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureMeApplication.class, args);
    }

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    // passwordEncoder goes in SecurityConfig.java — NOT here
}
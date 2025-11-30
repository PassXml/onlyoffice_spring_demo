package com.example.onlyofficedemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.example.onlyofficedemo", "com.example.onlyoffice"})
public class OnlyofficeDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlyofficeDemoApplication.class, args);
    }
}

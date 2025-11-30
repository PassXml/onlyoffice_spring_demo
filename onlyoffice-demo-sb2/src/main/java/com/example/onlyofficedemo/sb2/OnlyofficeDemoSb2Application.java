package com.example.onlyofficedemo.sb2;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.example.onlyofficedemo.sb2", "com.example.onlyoffice.sb2"})
public class OnlyofficeDemoSb2Application {

    public static void main(String[] args) {
        SpringApplication.run(OnlyofficeDemoSb2Application.class, args);
    }
}

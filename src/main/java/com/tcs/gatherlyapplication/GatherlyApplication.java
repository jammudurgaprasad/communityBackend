package com.tcs.gatherlyapplication;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.tcs")
public class GatherlyApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatherlyApplication.class, args);
    }
}

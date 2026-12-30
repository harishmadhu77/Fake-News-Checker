package com.example.fakenews;

import com.example.fakenews.config.DatasetProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(DatasetProperties.class)
public class FakeNewsCheckerApplication {
    public static void main(String[] args) {
        SpringApplication.run(FakeNewsCheckerApplication.class, args);
    }
}

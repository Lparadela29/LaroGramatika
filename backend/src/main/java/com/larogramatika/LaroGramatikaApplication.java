package com.larogramatika;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class LaroGramatikaApplication {

    public static void main(String[] args) {
        SpringApplication.run(LaroGramatikaApplication.class, args);
    }
}

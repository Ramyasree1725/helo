package com.mineops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories(basePackages = "com.mineops.repository", considerNestedRepositories = true)
public class MineOpsApplication {
    public static void main(String[] args) {
        SpringApplication.run(MineOpsApplication.class, args);
    }
}

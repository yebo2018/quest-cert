package com.questcert;

import org.springframework.boot.SpringApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class QuestCertApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuestCertApplication.class, args);
    }
}

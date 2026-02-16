package com.knowledgeqa;

import com.knowledgeqa.config.EnvLoader;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PrivateKnowledgeQaApplication {

    public static void main(String[] args) {
        EnvLoader.load();
        SpringApplication.run(PrivateKnowledgeQaApplication.class, args);
    }
}

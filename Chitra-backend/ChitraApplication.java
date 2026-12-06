package com.chitra;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.File;

@SpringBootApplication
public class ChitraApplication {
    private static final Logger log = LoggerFactory.getLogger(ChitraApplication.class);

    public static void main(String[] args) {
        // Load .env if present in root or backend directory
        try {
            Dotenv dotenv = null;
            File currentEnv = new File(".env");
            File parentEnv = new File("../.env");
            File backendEnv = new File("backend/.env");

            if (currentEnv.exists()) {
                dotenv = Dotenv.configure().ignoreIfMissing().load();
            } else if (backendEnv.exists()) {
                dotenv = Dotenv.configure().directory("backend").ignoreIfMissing().load();
            } else if (parentEnv.exists()) {
                dotenv = Dotenv.configure().directory("..").ignoreIfMissing().load();
            } else {
                dotenv = Dotenv.configure().ignoreIfMissing().load();
            }

            if (dotenv != null) {
                dotenv.entries().forEach(entry -> {
                    if (System.getProperty(entry.getKey()) == null) {
                        System.setProperty(entry.getKey(), entry.getValue());
                    }
                });
            }
        } catch (Exception e) {
            log.warn("Notice: .env file could not be parsed: {}", e.getMessage());
        }

        SpringApplication.run(ChitraApplication.class, args);
    }
}

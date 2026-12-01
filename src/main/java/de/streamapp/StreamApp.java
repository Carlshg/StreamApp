package de.streamapp;

import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class StreamApp {
    public static void main(String[] args) throws Exception {
        Path database = Path.of(System.getenv().getOrDefault("DATABASE_PATH", "data/streamapp.sqlite"));
        Files.createDirectories(database.toAbsolutePath().getParent());
        SpringApplication.run(StreamApp.class, args);
    }
}

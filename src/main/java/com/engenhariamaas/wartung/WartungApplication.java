package com.engenhariamaas.wartung;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableScheduling
public class WartungApplication {

	private static final Logger log = LoggerFactory.getLogger(WartungApplication.class);

	public static void main(String[] args) {

        //createLogDirectory();

		SpringApplication.run(WartungApplication.class, args);
	}

	 private static void createLogDirectory() {
	        Path logPath = Paths.get("C:/WartungApplication/logs");
	        try {
	            Files.createDirectories(logPath);
				log.info("Log directory created or already exists: {}", logPath.toAbsolutePath());
	        } catch (IOException e) {
				log.error("Error creating log directory", e);
			}
	    }
}

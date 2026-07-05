package com.engenhariamaas.inspection;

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
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO)
@EnableScheduling
public class InspectionApplication {

	private static final Logger log = LoggerFactory.getLogger(InspectionApplication.class);

	public static void main(String[] args) {

        //createLogDirectory();

		SpringApplication.run(InspectionApplication.class, args);
	}
	
	 private static void createLogDirectory() {
	        Path logPath = Paths.get("C:/InspectionApplication/logs");
	        try {
	            Files.createDirectories(logPath);
				log.info("Log directory created or already exists: {}", logPath.toAbsolutePath());
	        } catch (IOException e) {
				log.error("Error creating log directory", e);
			}
	    }
}

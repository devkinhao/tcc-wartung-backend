package com.engenhariamaas.inspection;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class InspectionApplication {

	public static void main(String[] args) {

		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
		System.out.println(encoder.encode("123"));
		
		// Cria o diretório de logs, se não existir
        //createLogDirectory();
		
     // Inicia a aplicação Spring Boot
		SpringApplication.run(InspectionApplication.class, args);
	}
	
	 private static void createLogDirectory() {
	        Path logPath = Paths.get("C:/CompressorApplication/logs");
	        try {
	            Files.createDirectories(logPath);
	            System.out.println("Diretório de logs criado ou já existe: " + logPath.toAbsolutePath());
	        } catch (IOException e) {
	            System.err.println("Erro ao criar o diretório de logs: " + e.getMessage());
	        }
	    }	

}

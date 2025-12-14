package com.compressor.inspecoes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CompressorApplication {

	public static void main(String[] args) {
		
		// Cria o diretório de logs, se não existir
        createLogDirectory();
		
     // Inicia a aplicação Spring Boot
		SpringApplication.run(CompressorApplication.class, args);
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

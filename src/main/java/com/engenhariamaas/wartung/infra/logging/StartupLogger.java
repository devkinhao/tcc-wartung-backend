package com.engenhariamaas.wartung.infra.logging;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Registra um resumo do ambiente a cada inicialização. Em produção o sistema roda como serviço
 * do Windows, sem console: o log responde qual versão, porta e banco estão em uso.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartupLogger {

    private final Environment environment;

    @EventListener(ApplicationReadyEvent.class)
    public void logStartupSummary() {
        String version = versionFromManifest();
        String port = environment.getProperty("server.port", "8080");
        String profiles = String.join(", ", environment.getActiveProfiles());
        Path logPath = Paths.get(System.getProperty("LOG_PATH",
                System.getenv().getOrDefault("LOG_PATH", "logs"))).toAbsolutePath();

        log.info("================ Wartung iniciado ================");
        log.info("Versão      : {}", version);
        log.info("Porta       : {}", port);
        log.info("Perfil      : {}", profiles.isBlank() ? "(padrão)" : profiles);
        log.info("Banco       : {}", maskCredentials(environment.getProperty("spring.datasource.url")));
        log.info("Logs em     : {}", logPath);
        log.info("=================================================");
    }

    private String versionFromManifest() {
        String version = getClass().getPackage().getImplementationVersion();
        // Sem manifesto de JAR quando roda pela IDE ou mvn spring-boot:run.
        return version != null ? version : "desenvolvimento";
    }

    /** Remove {@code ?password=...} da URL para a senha não ir em texto puro ao log. */
    private String maskCredentials(String datasourceUrl) {
        if (datasourceUrl == null) {
            return "(não configurado)";
        }
        return datasourceUrl.replaceAll("(?i)(password=)[^&;]*", "$1***");
    }
}

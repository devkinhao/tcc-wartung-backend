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
 * Registra, a cada inicialização, um resumo do ambiente em que a aplicação subiu.
 *
 * <p>Em produção o sistema roda como serviço do Windows, sem console visível: este
 * bloco é o que responde, olhando só o arquivo de log, perguntas como "qual versão
 * está instalada?", "subiu em qual porta?" e "conectou em qual banco?" — sem precisar
 * de acesso remoto à máquina do cliente.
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
        // Ao rodar pela IDE ou por mvn spring-boot:run não há manifesto de JAR empacotado.
        return version != null ? version : "desenvolvimento";
    }

    /**
     * A URL do datasource normalmente não traz senha (ela vem em propriedade separada),
     * mas pode trazer se alguém a informar no formato {@code ?password=...}. Esta
     * limpeza evita que isso acabe em texto puro dentro do arquivo de log.
     */
    private String maskCredentials(String datasourceUrl) {
        if (datasourceUrl == null) {
            return "(não configurado)";
        }
        return datasourceUrl.replaceAll("(?i)(password=)[^&;]*", "$1***");
    }
}

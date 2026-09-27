package com.engenhariamaas.wartung.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Prefixa todos os endpoints REST da aplicação com "/api", sem tocar em cada
 * controller individualmente. O predicate é restrito ao nosso pacote base para
 * não afetar os controllers do springdoc (Swagger UI / OpenAPI), que continuam
 * expostos nos caminhos padrão.
 *
 * Isso libera o restante do espaço de URLs (ex.: "/customers", "/inspections")
 * para as rotas do frontend, permitindo servir a Single Page Application (SPA)
 * e a API a partir da mesma origem — ver {@link SpaWebConfig}.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String BASE_PACKAGE = "com.engenhariamaas.wartung";

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", HandlerTypePredicate.forBasePackage(BASE_PACKAGE));
    }
}

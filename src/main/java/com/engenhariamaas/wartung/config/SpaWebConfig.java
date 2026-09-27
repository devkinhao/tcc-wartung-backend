package com.engenhariamaas.wartung.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * Serve o build do frontend (React) empacotado em classpath:/static e resolve
 * as rotas client-side do React Router: qualquer caminho que não corresponda a
 * um arquivo estático existente nem comece com "/api" cai de volta em
 * "index.html", permitindo que o React assuma a navegação (ex.: F5 em
 * "/customers/123").
 *
 * Caminhos sob "/api" que não casem com nenhum controller continuam
 * retornando 404, em vez de devolver o HTML da aplicação por engano.
 */
@Configuration
public class SpaWebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource requested = location.createRelative(resourcePath);
                        if (requested.exists() && requested.isReadable()) {
                            return requested;
                        }
                        if (resourcePath.startsWith("api/")) {
                            return null;
                        }
                        // Cai aqui em dois cenarios: (1) rota do React Router (ex.: "/customers/123"),
                        // que deve devolver o index.html; ou (2) o backend foi empacotado sem o build
                        // do frontend (ex.: imagem Docker so da API) e nao ha index.html algum. No
                        // segundo caso, devolver um ClassPathResource inexistente quebraria a resposta
                        // com 500 mais adiante — por isso confere a existencia aqui e cai para o 404
                        // padrao (retornando null) quando o arquivo nao esta presente.
                        Resource indexHtml = new ClassPathResource("/static/index.html");
                        return indexHtml.exists() ? indexHtml : null;
                    }
                });
    }
}

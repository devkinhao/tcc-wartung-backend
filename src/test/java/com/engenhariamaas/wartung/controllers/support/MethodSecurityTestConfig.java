package com.engenhariamaas.wartung.controllers.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/**
 * @WebMvcTest não carrega SecurityConfig, então @PreAuthorize não é avaliado
 * por padrão; este import habilita a checagem de method security nos testes
 * de controller que dependem dela.
 */
@TestConfiguration
@EnableMethodSecurity
public class MethodSecurityTestConfig {
}

package com.engenhariamaas.wartung.controllers.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

/** O @WebMvcTest não carrega SecurityConfig; este import habilita o method security. */
@TestConfiguration
@EnableMethodSecurity
public class MethodSecurityTestConfig {
}

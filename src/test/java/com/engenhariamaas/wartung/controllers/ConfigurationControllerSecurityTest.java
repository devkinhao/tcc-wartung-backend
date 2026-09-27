package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.controllers.support.MethodSecurityTestConfig;
import com.engenhariamaas.wartung.domain.config.ConfigurationService;
import com.engenhariamaas.wartung.infra.security.CustomUserDetailsService;
import com.engenhariamaas.wartung.infra.security.JwtTokenUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifica que GET /configurations é liberado para qualquer usuário autenticado,
 * enquanto PUT /configurations (restrito a ROLE_ADMIN via @PreAuthorize) rejeita
 * usuários sem o papel adequado, independente da cadeia de filtros JWT.
 */
@WebMvcTest(ConfigurationController.class)
@Import(MethodSecurityTestConfig.class)
class ConfigurationControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ConfigurationService configurationService;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymousIsRejectedOnRead() throws Exception {
        mockMvc.perform(get("/api/configurations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUserIsAllowedToRead() throws Exception {
        mockMvc.perform(get("/api/configurations"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminIsAllowedToRead() throws Exception {
        mockMvc.perform(get("/api/configurations"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousIsRejectedOnWrite() throws Exception {
        mockMvc.perform(put("/api/configurations")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"configurations\":{\"key\":\"value\"}}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUserIsForbiddenOnWrite() throws Exception {
        mockMvc.perform(put("/api/configurations")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"configurations\":{\"key\":\"value\"}}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminIsAllowedToWrite() throws Exception {
        mockMvc.perform(put("/api/configurations")
                        .with(csrf())
                        .contentType("application/json")
                        .content("{\"configurations\":{\"key\":\"value\"}}"))
                .andExpect(status().isNoContent());
    }
}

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
 * Ao contrário de /configurations (GET liberado a qualquer usuário autenticado),
 * /configurations/email é admin-only em GET e PUT — a senha SMTP não pode vazar
 * para um usuário sem o papel adequado.
 */
@WebMvcTest(EmailConfigurationController.class)
@Import(MethodSecurityTestConfig.class)
class EmailConfigurationControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ConfigurationService configurationService;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private static final String VALID_BODY =
            "{\"host\":\"smtp.example.com\",\"port\":587,\"username\":\"user\",\"fromAddress\":\"user@example.com\",\"sendCopyToSender\":false}";

    @Test
    void anonymousIsRejectedOnRead() throws Exception {
        mockMvc.perform(get("/api/configurations/email"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUserIsForbiddenOnRead() throws Exception {
        mockMvc.perform(get("/api/configurations/email"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminIsAllowedToRead() throws Exception {
        mockMvc.perform(get("/api/configurations/email"))
                .andExpect(status().isOk());
    }

    @Test
    void anonymousIsRejectedOnWrite() throws Exception {
        mockMvc.perform(put("/api/configurations/email")
                        .with(csrf())
                        .contentType("application/json")
                        .content(VALID_BODY))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void regularUserIsForbiddenOnWrite() throws Exception {
        mockMvc.perform(put("/api/configurations/email")
                        .with(csrf())
                        .contentType("application/json")
                        .content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminIsAllowedToWrite() throws Exception {
        mockMvc.perform(put("/api/configurations/email")
                        .with(csrf())
                        .contentType("application/json")
                        .content(VALID_BODY))
                .andExpect(status().isNoContent());
    }
}

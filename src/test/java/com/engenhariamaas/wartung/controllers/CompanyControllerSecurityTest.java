package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.controllers.support.MethodSecurityTestConfig;
import com.engenhariamaas.wartung.domain.company.CompanyService;
import com.engenhariamaas.wartung.infra.security.CustomUserDetailsService;
import com.engenhariamaas.wartung.infra.security.JwtTokenUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** /company é liberado a qualquer autenticado (decisão de produto); anônimo continua rejeitado e não exige ROLE_ADMIN. */
@WebMvcTest(CompanyController.class)
@Import(MethodSecurityTestConfig.class)
class CompanyControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CompanyService companyService;

    // O @WebMvcTest varre o JwtAuthenticationFilter; suas dependências precisam existir como beans.
    @MockBean
    private JwtTokenUtil jwtTokenUtil;
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymousIsRejected() throws Exception {
        mockMvc.perform(get("/api/company"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void authenticatedUserIsAllowed() throws Exception {
        mockMvc.perform(get("/api/company"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminIsAllowed() throws Exception {
        mockMvc.perform(get("/api/company"))
                .andExpect(status().isOk());
    }
}

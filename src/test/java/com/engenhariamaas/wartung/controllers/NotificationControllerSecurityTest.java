package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.controllers.support.MethodSecurityTestConfig;
import com.engenhariamaas.wartung.domain.notification.NotificationService;
import com.engenhariamaas.wartung.infra.security.CustomUserDetailsService;
import com.engenhariamaas.wartung.infra.security.JwtTokenUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** As notificações são sempre do usuário autenticado, então anônimo é rejeitado. */
@WebMvcTest(NotificationController.class)
@Import(MethodSecurityTestConfig.class)
class NotificationControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private NotificationService notificationService;

    @MockBean
    private JwtTokenUtil jwtTokenUtil;
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void anonymousIsRejected() throws Exception {
        mockMvc.perform(get("/api/notifications/unread-count"))
                .andExpect(status().isUnauthorized());
    }
}

package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserService;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceService;
import com.engenhariamaas.wartung.infra.security.CustomUserDetailsService;
import com.engenhariamaas.wartung.infra.security.JwtTokenUtil;
import com.engenhariamaas.wartung.infra.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * GET /users/{id}/avatar deve ser acessível apenas pelo próprio usuário
 * (regra aplicada via @PreAuthorize("#id == authentication.principal.user.id")).
 */
@WebMvcTest(UserController.class)
class UserControllerAvatarSecurityTest {

    @TestConfiguration
    @EnableMethodSecurity
    static class MethodSecurityTestConfig {
    }

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private UserPreferenceService userPreferenceService;

    // JwtAuthenticationFilter é varrido automaticamente pelo @WebMvcTest (implementa Filter);
    // suas dependências precisam existir como beans para o contexto subir.
    @MockBean
    private JwtTokenUtil jwtTokenUtil;
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Authentication authenticationFor(Long userId, String username) {
        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        UserDetailsImpl principal = new UserDetailsImpl(user);
        return new UsernamePasswordAuthenticationToken(principal, null, List.of());
    }

    @Test
    void userCanAccessOwnAvatar() throws Exception {
        when(userService.getAvatarByUserId(5L))
                .thenReturn(ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(new byte[]{1, 2, 3}));

        mockMvc.perform(get("/users/5/avatar").with(authentication(authenticationFor(5L, "alice"))))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotAccessAnotherUsersAvatar() throws Exception {
        mockMvc.perform(get("/users/999/avatar").with(authentication(authenticationFor(5L, "alice"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }
}

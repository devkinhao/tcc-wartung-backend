package com.engenhariamaas.wartung.controllers;

import com.engenhariamaas.wartung.controllers.support.MethodSecurityTestConfig;
import com.engenhariamaas.wartung.domain.user.User;
import com.engenhariamaas.wartung.domain.user.UserService;
import com.engenhariamaas.wartung.domain.user.preference.UserPreferenceService;
import com.engenhariamaas.wartung.infra.image.AvatarImageProcessor;
import com.engenhariamaas.wartung.infra.security.CustomUserDetailsService;
import com.engenhariamaas.wartung.infra.security.JwtTokenUtil;
import com.engenhariamaas.wartung.infra.security.UserDetailsImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.Optional;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(MethodSecurityTestConfig.class)
class UserControllerAvatarSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private UserPreferenceService userPreferenceService;

    // O @WebMvcTest varre o JwtAuthenticationFilter; suas dependências precisam existir como beans.
    @MockBean
    private JwtTokenUtil jwtTokenUtil;
    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    private Authentication authenticationFor(Long userId, String username, String... authorities) {
        User user = new User();
        user.setId(userId);
        user.setUsername(username);
        UserDetailsImpl principal = new UserDetailsImpl(user);
        return new UsernamePasswordAuthenticationToken(principal, null,
                Arrays.stream(authorities).map(SimpleGrantedAuthority::new).toList());
    }

    @Test
    void anonymousIsRejected() throws Exception {
        mockMvc.perform(get("/api/users/5/avatar"))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(userService);
    }

    @Test
    void userCanAccessOwnAvatar() throws Exception {
        when(userService.findAvatar(5L))
                .thenReturn(Optional.of(new AvatarImageProcessor.ProcessedImage(new byte[]{1, 2, 3}, "image/png")));

        mockMvc.perform(get("/api/users/5/avatar").with(authentication(authenticationFor(5L, "alice"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }

    @Test
    void userWithoutAvatarGetsNotFound() throws Exception {
        when(userService.findAvatar(5L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/users/5/avatar").with(authentication(authenticationFor(5L, "alice"))))
                .andExpect(status().isNotFound());
    }

    @Test
    void userCannotAccessAnotherUsersAvatar() throws Exception {
        mockMvc.perform(get("/api/users/999/avatar").with(authentication(authenticationFor(5L, "alice"))))
                .andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void adminCanAccessAnotherUsersAvatar() throws Exception {
        when(userService.findAvatar(5L))
                .thenReturn(Optional.of(new AvatarImageProcessor.ProcessedImage(new byte[]{1, 2, 3}, "image/png")));

        mockMvc.perform(get("/api/users/5/avatar").with(authentication(authenticationFor(1L, "admin", "ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));
    }
}

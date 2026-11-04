package com.engenhariamaas.wartung.infra.security;

import com.engenhariamaas.wartung.domain.user.User;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JwtAuthenticationFilterTest {

    private static final String TOKEN = "valid-token";
    private static final Long USER_ID = 7L;

    private final JwtTokenUtil jwtTokenUtil = mock(JwtTokenUtil.class);
    private final CustomUserDetailsService userDetailsService = mock(CustomUserDetailsService.class);
    private final FilterChain filterChain = mock(FilterChain.class);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtTokenUtil, userDetailsService);

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
        MDC.clear();
    }

    private MockHttpServletRequest requestWithToken() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/customers");
        request.addHeader("Authorization", "Bearer " + TOKEN);
        return request;
    }

    private UserDetailsImpl userDetails(boolean active) {
        User user = new User();
        user.setId(USER_ID);
        user.setUsername("maria");
        user.setIsActive(active);
        return new UserDetailsImpl(user);
    }

    private void givenValidTokenOf(String username) {
        when(jwtTokenUtil.isTokenValid(TOKEN)).thenReturn(true);
        when(jwtTokenUtil.getUsernameFromToken(TOKEN)).thenReturn(username);
        when(jwtTokenUtil.getUserIdFromToken(TOKEN)).thenReturn(USER_ID);
    }

    @Test
    void authenticatesWhenTokenBelongsToAnActiveUser() throws Exception {
        givenValidTokenOf("maria");
        when(userDetailsService.loadUserByUsername("maria")).thenReturn(userDetails(true));

        MockHttpServletRequest request = requestWithToken();
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doesNotAuthenticateWhenUserWasDeactivated() throws Exception {
        givenValidTokenOf("maria");
        when(userDetailsService.loadUserByUsername("maria")).thenReturn(userDetails(false));

        MockHttpServletRequest request = requestWithToken();
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doesNotAuthenticateWhenTokenBelongsToAnotherUserWithTheSameName() throws Exception {
        givenValidTokenOf("maria");
        when(jwtTokenUtil.getUserIdFromToken(TOKEN)).thenReturn(USER_ID + 1);
        when(userDetailsService.loadUserByUsername("maria")).thenReturn(userDetails(true));

        MockHttpServletRequest request = requestWithToken();
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doesNotAuthenticateNorFailWhenUserNoLongerExists() throws Exception {
        givenValidTokenOf("maria");
        when(userDetailsService.loadUserByUsername("maria")).thenThrow(new UsernameNotFoundException("User not found"));

        MockHttpServletRequest request = requestWithToken();
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, filterChain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }
}

package com.engenhariamaas.wartung.infra.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.engenhariamaas.wartung.infra.logging.RequestLoggingFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenUtil jwtTokenUtil;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = header.substring(7);

        if (!jwtTokenUtil.isTokenValid(token)) {
            log.debug("Invalid or expired JWT received at {} {}", request.getMethod(), request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        String username = jwtTokenUtil.getUsernameFromToken(token);

        Optional<UserDetails> user = findActiveUser(username, jwtTokenUtil.getUserIdFromToken(token));

        if (user.isEmpty()) {
            log.debug("JWT of an inactive or unknown user '{}' rejected at {} {}",
                    username, request.getMethod(), request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        UserDetails userDetails = user.get();

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Publica o usuário no MDC; a limpeza é do RequestLoggingFilter.
        MDC.put(RequestLoggingFilter.USER_MDC_KEY, username);

        filterChain.doFilter(request, response);
    }

    /** O token continua válido depois que o usuário é desativado ou removido, então o cadastro é conferido a cada requisição. O id impede que valha para um novo usuário com o mesmo nome. */
    private Optional<UserDetails> findActiveUser(String username, Long tokenUserId) {
        try {
            UserDetailsImpl userDetails = userDetailsService.loadUserByUsername(username);
            boolean sameUser = Objects.equals(userDetails.getUser().getId(), tokenUserId);
            return userDetails.isEnabled() && sameUser ? Optional.of(userDetails) : Optional.empty();
        } catch (UsernameNotFoundException ex) {
            return Optional.empty();
        }
    }
}
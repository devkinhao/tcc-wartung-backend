package com.engenhariamaas.inspection.controllers.auth;

import com.engenhariamaas.inspection.controllers.auth.dto.LoginRequestDTO;
import com.engenhariamaas.inspection.controllers.auth.dto.LoginResponseDTO;
import com.engenhariamaas.inspection.infra.security.JwtTokenUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;

    public AuthenticationController(
            AuthenticationManager authenticationManager,
            JwtTokenUtil jwtTokenUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.username(),
                                    request.password()
                            )
                    );

            String token = jwtTokenUtil.generateToken(
                    (UserDetails) authentication.getPrincipal()
            );

            return ResponseEntity.ok(new LoginResponseDTO(token));

        } catch (BadCredentialsException ex) {
            // usuário ou senha inválidos
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
}

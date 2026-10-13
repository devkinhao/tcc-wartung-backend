package com.engenhariamaas.wartung.controllers.auth;

import com.engenhariamaas.wartung.controllers.auth.dto.ForgotPasswordRequestDTO;
import com.engenhariamaas.wartung.controllers.auth.dto.LoginRequestDTO;
import com.engenhariamaas.wartung.controllers.auth.dto.LoginResponseDTO;
import com.engenhariamaas.wartung.controllers.auth.dto.ResetPasswordRequestDTO;
import com.engenhariamaas.wartung.domain.user.UserService;
import com.engenhariamaas.wartung.domain.user.passwordreset.PasswordResetService;
import com.engenhariamaas.wartung.infra.security.JwtTokenUtil;
import com.engenhariamaas.wartung.infra.security.UserDetailsImpl;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenUtil jwtTokenUtil;
    private final PasswordResetService passwordResetService;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(
            @RequestBody LoginRequestDTO request,
            HttpServletRequest httpRequest
    ) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    request.username(),
                                    request.password()
                            )
                    );

            String token = jwtTokenUtil.generateToken((UserDetailsImpl) authentication.getPrincipal());

            userService.registerAccess(authentication.getName());
            log.info("Successful login for user '{}'", request.username());

            return ResponseEntity.ok(new LoginResponseDTO(token));

        } catch (BadCredentialsException ex) {
            // WARN com o IP: tentativas repetidas indicam adivinhação de senha. A senha nunca é registrada.
            log.warn("Login attempt rejected for user '{}' (origin {})",
                    request.username(), httpRequest.getRemoteAddr());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        log.info("Password reset request received");
        passwordResetService.requestReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        // O token não é registrado: permite redefinir a senha enquanto não expirar.
        passwordResetService.resetPassword(request.token(), request.newPassword());
        log.info("Password successfully reset via recovery token");
        return ResponseEntity.noContent().build();
    }
}

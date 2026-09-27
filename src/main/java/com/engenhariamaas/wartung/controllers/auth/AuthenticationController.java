package com.engenhariamaas.wartung.controllers.auth;

import com.engenhariamaas.wartung.controllers.auth.dto.ForgotPasswordRequestDTO;
import com.engenhariamaas.wartung.controllers.auth.dto.LoginRequestDTO;
import com.engenhariamaas.wartung.controllers.auth.dto.LoginResponseDTO;
import com.engenhariamaas.wartung.controllers.auth.dto.ResetPasswordRequestDTO;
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

            log.info("Login bem-sucedido do usuário '{}'", request.username());

            return ResponseEntity.ok(new LoginResponseDTO(token));

        } catch (BadCredentialsException ex) {
            // Nível WARN e com o IP de origem: tentativas repetidas aqui são o sinal de
            // que alguém está tentando adivinhar uma senha. A senha enviada nunca é
            // registrada, apenas o usuário informado.
            log.warn("Tentativa de login rejeitada para o usuário '{}' (origem {})",
                    request.username(), httpRequest.getRemoteAddr());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequestDTO request) {
        log.info("Solicitação de redefinição de senha recebida");
        passwordResetService.requestReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequestDTO request) {
        // O token não é registrado: ele é credencial de uso único e vale para
        // redefinir a senha enquanto não expirar.
        passwordResetService.resetPassword(request.token(), request.newPassword());
        log.info("Senha redefinida com sucesso via token de recuperação");
        return ResponseEntity.noContent().build();
    }
}

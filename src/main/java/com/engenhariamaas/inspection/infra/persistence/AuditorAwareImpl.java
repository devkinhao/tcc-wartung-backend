package com.engenhariamaas.inspection.infra.persistence;

import com.engenhariamaas.inspection.domain.user.User;
import com.engenhariamaas.inspection.infra.security.UserDetailsImpl;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class AuditorAwareImpl implements AuditorAware<Long> {

    @Override
    public Optional<Long> getCurrentAuditor() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication.getPrincipal().equals("anonymousUser")) {
            return Optional.empty();
        }

        UserDetailsImpl principal = (UserDetailsImpl) authentication.getPrincipal();
        return Optional.of(principal.getUser().getId());
    }
}



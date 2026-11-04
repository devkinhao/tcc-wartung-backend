package com.engenhariamaas.wartung.infra.security;

import com.engenhariamaas.wartung.domain.user.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtTokenUtilTest {

    @Test
    void tokenCarriesTheIdOfTheUserItWasIssuedTo() {
        JwtTokenUtil jwtTokenUtil = new JwtTokenUtil();
        ReflectionTestUtils.setField(jwtTokenUtil, "secret", "0123456789012345678901234567890123456789");
        ReflectionTestUtils.setField(jwtTokenUtil, "expiration", 60_000L);

        User user = new User();
        user.setId(7L);
        user.setUsername("maria");

        String token = jwtTokenUtil.generateToken(new UserDetailsImpl(user));

        assertThat(jwtTokenUtil.getUserIdFromToken(token)).isEqualTo(7L);
        assertThat(jwtTokenUtil.getUsernameFromToken(token)).isEqualTo("maria");
    }
}

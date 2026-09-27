package com.engenhariamaas.wartung.infra.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class LoginRateLimitFilterTest {

    private final LoginRateLimitFilter filter = new LoginRateLimitFilter();

    private MockHttpServletRequest loginRequest(String ip) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        request.setRemoteAddr(ip);
        return request;
    }

    @Test
    void allowsUpToLimitRequestsPerIp() throws Exception {
        FilterChain filterChain = mock(FilterChain.class);

        for (int i = 0; i < 5; i++) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(loginRequest("10.0.0.1"), response, filterChain);
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    @Test
    void rejectsRequestBeyondLimitWithTooManyRequests() throws Exception {
        FilterChain filterChain = mock(FilterChain.class);
        String ip = "10.0.0.2";

        for (int i = 0; i < 5; i++) {
            filter.doFilter(loginRequest(ip), new MockHttpServletResponse(), filterChain);
        }

        MockHttpServletResponse blockedResponse = new MockHttpServletResponse();
        filter.doFilter(loginRequest(ip), blockedResponse, filterChain);

        assertThat(blockedResponse.getStatus()).isEqualTo(429);
    }

    @Test
    void setsRetryAfterHeaderWhenBlocked() throws Exception {
        FilterChain filterChain = mock(FilterChain.class);
        String ip = "10.0.0.8";

        for (int i = 0; i < 5; i++) {
            filter.doFilter(loginRequest(ip), new MockHttpServletResponse(), filterChain);
        }

        MockHttpServletResponse blockedResponse = new MockHttpServletResponse();
        filter.doFilter(loginRequest(ip), blockedResponse, filterChain);

        String retryAfter = blockedResponse.getHeader("Retry-After");
        assertThat(retryAfter).isNotNull();
        assertThat(Long.parseLong(retryAfter)).isBetween(1L, 12L);
    }

    @Test
    void tracksLimitsIndependentlyPerIp() throws Exception {
        FilterChain filterChain = mock(FilterChain.class);

        for (int i = 0; i < 5; i++) {
            filter.doFilter(loginRequest("10.0.0.3"), new MockHttpServletResponse(), filterChain);
        }

        MockHttpServletResponse otherIpResponse = new MockHttpServletResponse();
        filter.doFilter(loginRequest("10.0.0.4"), otherIpResponse, filterChain);

        assertThat(otherIpResponse.getStatus()).isEqualTo(200);
    }

    @Test
    void doesNotRateLimitOtherEndpoints() throws Exception {
        FilterChain filterChain = mock(FilterChain.class);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/customers");
        request.setRemoteAddr("10.0.0.5");

        for (int i = 0; i < 10; i++) {
            MockHttpServletResponse response = new MockHttpServletResponse();
            filter.doFilter(request, response, filterChain);
            assertThat(response.getStatus()).isEqualTo(200);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void evictStaleBucketsRemovesFullyRefilledBuckets() {
        Bucket untouchedBucket = Bucket.builder()
                .addLimit(Bandwidth.builder().capacity(5).refillGreedy(5, Duration.ofMinutes(1)).build())
                .build();

        Map<String, Bucket> buckets = (Map<String, Bucket>) ReflectionTestUtils.getField(filter, "bucketsByIp");
        buckets.put("10.0.0.6", untouchedBucket);

        filter.evictStaleBuckets();

        assertThat(buckets).doesNotContainKey("10.0.0.6");
    }

    @Test
    @SuppressWarnings("unchecked")
    void evictStaleBucketsKeepsPartiallyConsumedBuckets() throws Exception {
        FilterChain filterChain = mock(FilterChain.class);
        for (int i = 0; i < 5; i++) {
            filter.doFilter(loginRequest("10.0.0.7"), new MockHttpServletResponse(), filterChain);
        }

        filter.evictStaleBuckets();

        Map<String, ?> buckets = (Map<String, ?>) ReflectionTestUtils.getField(filter, "bucketsByIp");
        // A chave do bucket é composta por IP + caminho, para que o limite de /login e
        // o de /forgot-password sejam contados separadamente para a mesma origem.
        assertThat(buckets).containsKey("10.0.0.7:/api/auth/login");
    }
}

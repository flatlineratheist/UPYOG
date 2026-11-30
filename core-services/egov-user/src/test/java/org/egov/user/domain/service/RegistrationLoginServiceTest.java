package org.egov.user.domain.service;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class RegistrationLoginServiceTest {
    @Test
    void registrationProofExpiresIsBoundToUserAndCannotBeReplayed() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        ValueOperations<String, String> values = mock(ValueOperations.class);
        when(redis.opsForValue()).thenReturn(values);
        RegistrationLoginService service = new RegistrationLoginService(redis);
        String token = service.issue("citizen-a");
        verify(values).set("user:registration-login:" + token, "citizen-a", Duration.ofSeconds(30));

        AtomicReference<String> stored = new AtomicReference<>("citizen-a");
        when(redis.execute(any(RedisScript.class), anyList()))
                .thenAnswer(call -> stored.getAndSet(null));
        assertTrue(service.consume(token, "citizen-a"));
        assertFalse(service.consume(token, "citizen-a"));

        stored.set("citizen-a");
        assertFalse(service.consume(token, "citizen-b"));
        assertFalse(service.consume(token, "citizen-a"));
    }

    @Test
    void callerSuppliedTrueFlagCannotAuthorizeLogin() {
        StringRedisTemplate redis = mock(StringRedisTemplate.class);
        RegistrationLoginService service = new RegistrationLoginService(redis);
        assertFalse(service.consume("true", "citizen-a"));
        assertFalse(service.consume(null, "citizen-a"));
        assertThrows(IllegalArgumentException.class, () -> service.issue(null));
        verifyNoInteractions(redis);
    }
}

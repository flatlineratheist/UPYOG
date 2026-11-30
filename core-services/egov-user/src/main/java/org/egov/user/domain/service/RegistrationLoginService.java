package org.egov.user.domain.service;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Collections;
import java.util.UUID;

@Service
public class RegistrationLoginService {
    private static final String KEY_PREFIX = "user:registration-login:";
    private static final DefaultRedisScript<String> CONSUME = new DefaultRedisScript<>(
            "local value = redis.call('GET', KEYS[1]); redis.call('DEL', KEYS[1]); return value", String.class);
    private final StringRedisTemplate redis;

    public RegistrationLoginService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public String issue(String userUuid) {
        if (userUuid == null || userUuid.isEmpty())
            throw new IllegalArgumentException("A registered user UUID is required");
        String token = UUID.randomUUID().toString();
        redis.opsForValue().set(KEY_PREFIX + token, userUuid, Duration.ofSeconds(30));
        return token;
    }

    public boolean consume(String token, String userUuid) {
        if (token == null || token.length() != 36 || userUuid == null)
            return false;
        // Registration proof is bound to one user and consumed atomically, including failed matches.
        return userUuid.equals(redis.execute(CONSUME, Collections.singletonList(KEY_PREFIX + token)));
    }
}

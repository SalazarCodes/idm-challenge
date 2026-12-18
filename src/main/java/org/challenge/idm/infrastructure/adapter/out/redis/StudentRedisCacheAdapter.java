package org.challenge.idm.infrastructure.adapter.out.redis;

import lombok.RequiredArgsConstructor;
import org.challenge.idm.application.dto.StudentResponseDTO;
import org.challenge.idm.domain.port.out.StudentCachePort;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
@RequiredArgsConstructor
public class StudentRedisCacheAdapter implements StudentCachePort {

    private static final Duration CACHE_TTL = Duration.ofMinutes(10);

    private final ReactiveRedisTemplate<String, StudentResponseDTO> redisTemplate;

    @Override
    public Mono<StudentResponseDTO> get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public Mono<Void> put(String key, StudentResponseDTO value) {
        return redisTemplate.opsForValue().set(key, value, CACHE_TTL).then();
    }

    @Override
    public Mono<Void> evict(String key) {

        return redisTemplate.delete(key).then();
    }
}

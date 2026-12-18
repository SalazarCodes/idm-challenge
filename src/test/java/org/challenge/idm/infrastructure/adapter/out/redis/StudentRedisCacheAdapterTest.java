package org.challenge.idm.infrastructure.adapter.out.redis;

import org.challenge.idm.application.dto.StudentResponseDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveValueOperations;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Duration;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentRedisCacheAdapterTest {

    @Mock
    private ReactiveRedisTemplate<String, StudentResponseDTO> redisTemplate;
    @Mock
    private ReactiveValueOperations<String, StudentResponseDTO> valueOperations;

    @InjectMocks
    private StudentRedisCacheAdapter adapter;

    @Test
    @DisplayName("given key when get then returns value from redis")
    void givenKey_whenGet_thenReturnsValue() {
        StudentResponseDTO expected = new StudentResponseDTO("id-1", "Juan", "Perez", "ACTIVO", 20);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("student:id-1")).thenReturn(Mono.just(expected));

        StepVerifier.create(adapter.get("student:id-1"))
                .expectNext(expected)
                .verifyComplete();
    }

    @Test
    @DisplayName("given key and value when put then stores with fixed ttl")
    void givenKeyAndValue_whenPut_thenStoresWithFixedTtl() {
        StudentResponseDTO value = new StudentResponseDTO("id-1", "Juan", "Perez", "ACTIVO", 20);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.set("student:id-1", value, Duration.ofMinutes(10))).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.put("student:id-1", value))
                .verifyComplete();

        verify(valueOperations).set("student:id-1", value, Duration.ofMinutes(10));
    }

    @Test
    @DisplayName("given key when evict then deletes from redis")
    void givenKey_whenEvict_thenDeletesFromRedis() {
        when(redisTemplate.delete("student:id-1")).thenReturn(Mono.just(1L));

        StepVerifier.create(adapter.evict("student:id-1"))
                .verifyComplete();

        verify(redisTemplate).delete("student:id-1");
    }
}

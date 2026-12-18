package org.challenge.idm.domain.port.out;

import org.challenge.idm.application.dto.StudentResponseDTO;
import reactor.core.publisher.Mono;

public interface StudentCachePort {

    Mono<StudentResponseDTO> get(String key);

    Mono<Void> put(String key, StudentResponseDTO value);

    Mono<Void> evict(String key);
}

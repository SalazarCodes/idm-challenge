package org.challenge.idm.domain.port.in;

import org.challenge.idm.application.dto.StudentRequestDTO;
import org.challenge.idm.application.dto.StudentResponseDTO;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Input port (Use Case) for student management.
 * Part of the domain core in hexagonal architecture.
 */
public interface StudentUseCase {

    Mono<StudentResponseDTO> create(StudentRequestDTO dto);

    Mono<StudentResponseDTO> findById(String id);

    Flux<StudentResponseDTO> findByFilter(String estado);

    Mono<StudentResponseDTO> update(String id, StudentRequestDTO dto);

    Mono<Void> delete(String id);
}

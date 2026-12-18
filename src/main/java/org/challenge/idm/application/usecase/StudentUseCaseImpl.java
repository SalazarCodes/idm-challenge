package org.challenge.idm.application.usecase;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.challenge.idm.application.dto.StudentRequestDTO;
import org.challenge.idm.application.dto.StudentResponseDTO;
import org.challenge.idm.application.mapper.StudentMapper;
import org.challenge.idm.application.strategy.StudentSearchStrategyFactory;
import org.challenge.idm.domain.exception.DatabaseUnavailableException;
import org.challenge.idm.domain.exception.DuplicateStudentException;
import org.challenge.idm.domain.exception.StudentNotFoundException;
import org.challenge.idm.domain.port.in.StudentUseCase;
import org.challenge.idm.domain.port.out.StudentCachePort;
import org.challenge.idm.domain.port.out.StudentRepositoryPort;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import io.r2dbc.spi.R2dbcException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Optional;

/**
 * Implementation of student use case.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class StudentUseCaseImpl implements StudentUseCase {

    private final StudentRepositoryPort repositoryPort;
    private final StudentMapper studentMapper;
    private final StudentSearchStrategyFactory strategyFactory;
    private final StudentCachePort cachePort;

    @Override
    public Mono<StudentResponseDTO> create(StudentRequestDTO dto) {
        var student = studentMapper.toDomain(dto);
        log.info("Creating student with id: {}", student.id());

        return withInfrastructureHandling(
                repositoryPort.existsById(student.id())
                        .flatMap(exists -> {
                            if (Boolean.TRUE.equals(exists)) {
                                log.error("Create failed: student with id [{}] already exists", student.id());
                                return Mono.error(new DuplicateStudentException(student.id()));
                            }
                            return repositoryPort.save(student);
                        })
                        .map(studentMapper::toResponse)
                        .flatMap(response -> cachePort.put(cacheKey(response.id()), response)
                                .thenReturn(response)),
                "creating student"
        )
                .doOnSuccess(v -> log.info("Student successfully created with id: {}", student.id()))
                .doOnError(DuplicateStudentException.class,
                        e -> log.error("Duplicate error: {}", e.getMessage()))
                .doOnError(e -> !(e instanceof DuplicateStudentException),
                        e -> log.error(
                                "Unexpected error while creating student [{}]: {}",
                                student.id(),
                                e.getMessage()));
    }

    @Override
    public Mono<StudentResponseDTO> findById(String id) {
        log.info("Finding student by id: {}", id);
        return withInfrastructureHandling(
                cachePort.get(cacheKey(id))
                        .switchIfEmpty(
                                Mono.defer(() -> repositoryPort.findById(id)
                                        .switchIfEmpty(Mono.error(new StudentNotFoundException(id)))
                                        .map(studentMapper::toResponse)
                                        .flatMap(response -> cachePort.put(cacheKey(id), response)
                                                .thenReturn(response)))
                        ),
                "finding student by id"
        );
    }

    @Override
    public Flux<StudentResponseDTO> findByFilter(String estado) {
        String normalizedFilter = Optional.ofNullable(estado)
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(String::toUpperCase)
                .orElse("");
        log.info("Finding students with filter: {}", normalizedFilter);
        return withInfrastructureHandling(
                strategyFactory.resolve(normalizedFilter)
                        .search(repositoryPort)
                        .map(studentMapper::toResponse)
        );
    }

    @Override
    public Mono<StudentResponseDTO> update(String id, StudentRequestDTO dto) {
        var student = studentMapper.toDomainWithId(id, dto);
        log.info("Updating student with id: {}", id);

        return withInfrastructureHandling(
                repositoryPort.existsById(id)
                        .flatMap(exists -> {
                            if (!Boolean.TRUE.equals(exists)) {
                                return Mono.error(new StudentNotFoundException(id));
                            }
                            return repositoryPort.update(student);
                        })
                        .switchIfEmpty(Mono.error(new StudentNotFoundException(id)))
                        .map(studentMapper::toResponse)
                        .flatMap(response -> cachePort.put(cacheKey(id), response).thenReturn(response)),
                "updating student"
        );
    }

    @Override
    public Mono<Void> delete(String id) {
        log.info("Deleting student with id: {}", id);
        return withInfrastructureHandling(
                repositoryPort.existsById(id)
                        .flatMap(exists -> {
                            if (!Boolean.TRUE.equals(exists)) {
                                return Mono.error(new StudentNotFoundException(id));
                            }
                            return repositoryPort.deleteById(id).then(cachePort.evict(cacheKey(id)));
                        }),
                "deleting student"
        );
    }

    private String cacheKey(String id) {
        return "student:%s".formatted(id);
    }

    private <T> Mono<T> withInfrastructureHandling(Mono<T> source, String operation) {
        return source.onErrorResume(this::isInfrastructureError,
                ex -> Mono.error(new DatabaseUnavailableException(operation + " failed: " + ex.getMessage())));
    }

    private <T> Flux<T> withInfrastructureHandling(Flux<T> source) {
        return source.onErrorResume(this::isInfrastructureError,
                ex ->
                        Flux.error(new DatabaseUnavailableException("finding students by filter" + " failed: "
                                + ex.getMessage())));
    }

    private boolean isInfrastructureError(Throwable exception) {
        return exception instanceof DataAccessException
                || exception instanceof R2dbcException;
    }
}

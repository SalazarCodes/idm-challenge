package org.challenge.idm.application.usecase;

import org.challenge.idm.application.dto.StudentRequestDTO;
import org.challenge.idm.application.dto.StudentResponseDTO;
import org.challenge.idm.application.mapper.StudentMapper;
import org.challenge.idm.application.strategy.StudentSearchStrategy;
import org.challenge.idm.application.strategy.StudentSearchStrategyFactory;
import org.challenge.idm.domain.exception.DatabaseUnavailableException;
import org.challenge.idm.domain.exception.DuplicateStudentException;
import org.challenge.idm.domain.exception.StudentNotFoundException;
import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.model.StudentStatus;
import org.challenge.idm.domain.port.out.StudentCachePort;
import org.challenge.idm.domain.port.out.StudentRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentUseCaseImplTest {

    @Mock
    private StudentRepositoryPort repositoryPort;
    @Mock
    private StudentMapper studentMapper;
    @Mock
    private StudentSearchStrategyFactory strategyFactory;
    @Mock
    private StudentSearchStrategy strategy;
    @Mock
    private StudentCachePort cachePort;

    @InjectMocks
    private StudentUseCaseImpl studentUseCase;

    private StudentRequestDTO requestDTO;
    private Student student;
    private StudentResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestDTO = new StudentRequestDTO(null, "Juan", "Perez", "ACTIVO", 20);
        student = new Student("uuid-001", "Juan", "Perez", StudentStatus.ACTIVO, 20);
        responseDTO = new StudentResponseDTO("uuid-001", "Juan", "Perez", "ACTIVO", 20);
    }

    @Test
    @DisplayName("create: returns response when student is saved")
    void create_success() {
        when(studentMapper.toDomain(requestDTO)).thenReturn(student);
        when(repositoryPort.existsById("uuid-001")).thenReturn(Mono.just(false));
        when(repositoryPort.save(student)).thenReturn(Mono.just(student));
        when(studentMapper.toResponse(student)).thenReturn(responseDTO);
        when(cachePort.put(eq("student:uuid-001"), eq(responseDTO))).thenReturn(Mono.empty());

        StepVerifier.create(studentUseCase.create(requestDTO))
                .expectNext(responseDTO)
                .verifyComplete();
    }

    @Test
    @DisplayName("create: fails when id already exists")
    void create_duplicate() {
        when(studentMapper.toDomain(requestDTO)).thenReturn(student);
        when(repositoryPort.existsById("uuid-001")).thenReturn(Mono.just(true));

        StepVerifier.create(studentUseCase.create(requestDTO))
                .expectError(DuplicateStudentException.class)
                .verify();

        verify(repositoryPort, never()).save(any());
    }

    @Test
    @DisplayName("create: maps infra errors using onErrorResume")
    void create_infraError_mappedToDatabaseUnavailable() {
        when(studentMapper.toDomain(requestDTO)).thenReturn(student);
        when(repositoryPort.existsById("uuid-001"))
                .thenReturn(Mono.error(new DataAccessResourceFailureException("db down")));

        StepVerifier.create(studentUseCase.create(requestDTO))
                .expectError(DatabaseUnavailableException.class)
                .verify();
    }

    @Test
    @DisplayName("findById: returns cached student first")
    void findById_fromCache() {
        when(cachePort.get("student:uuid-001")).thenReturn(Mono.just(responseDTO));

        StepVerifier.create(studentUseCase.findById("uuid-001"))
                .expectNext(responseDTO)
                .verifyComplete();

        verify(repositoryPort, never()).findById(any());
    }

    @Test
    @DisplayName("findById: reads from repository when cache is empty")
    void findById_fromRepository() {
        when(cachePort.get("student:uuid-001")).thenReturn(Mono.empty());
        when(repositoryPort.findById("uuid-001")).thenReturn(Mono.just(student));
        when(studentMapper.toResponse(student)).thenReturn(responseDTO);
        when(cachePort.put(eq("student:uuid-001"), eq(responseDTO))).thenReturn(Mono.empty());

        StepVerifier.create(studentUseCase.findById("uuid-001"))
                .expectNext(responseDTO)
                .verifyComplete();
    }

    @Test
    @DisplayName("findById: fails when student does not exist")
    void findById_notFound() {
        when(cachePort.get("student:uuid-404")).thenReturn(Mono.empty());
        when(repositoryPort.findById("uuid-404")).thenReturn(Mono.empty());

        StepVerifier.create(studentUseCase.findById("uuid-404"))
                .expectError(StudentNotFoundException.class)
                .verify();
    }

    @Test
    @DisplayName("findByFilter: applies strategy and maps response")
    void findByFilter_success() {
        when(strategyFactory.resolve("ACTIVO")).thenReturn(strategy);
        when(strategy.search(repositoryPort)).thenReturn(Flux.just(student));
        when(studentMapper.toResponse(student)).thenReturn(responseDTO);

        StepVerifier.create(studentUseCase.findByFilter("ACTIVO"))
                .expectNext(responseDTO)
                .verifyComplete();
    }

    @Test
    @DisplayName("findByFilter: normalizes null filter to empty value")
    void findByFilter_nullFilter_normalized() {
        when(strategyFactory.resolve("")).thenReturn(strategy);
        when(strategy.search(repositoryPort)).thenReturn(Flux.empty());

        StepVerifier.create(studentUseCase.findByFilter(null))
                .verifyComplete();
    }

    @Test
    @DisplayName("findByFilter: maps infra errors using onErrorResume")
    void findByFilter_infraError_mappedToDatabaseUnavailable() {
        when(strategyFactory.resolve("ACTIVO")).thenReturn(strategy);
        when(strategy.search(repositoryPort))
                .thenReturn(Flux.error(new DataAccessResourceFailureException("redis unavailable")));

        StepVerifier.create(studentUseCase.findByFilter("ACTIVO"))
                .expectError(DatabaseUnavailableException.class)
                .verify();
    }

    @Test
    @DisplayName("update: updates existing student and refreshes cache")
    void update_success() {
        when(studentMapper.toDomainWithId("uuid-001", requestDTO)).thenReturn(student);
        when(repositoryPort.existsById("uuid-001")).thenReturn(Mono.just(true));
        when(repositoryPort.update(student)).thenReturn(Mono.just(student));
        when(studentMapper.toResponse(student)).thenReturn(responseDTO);
        when(cachePort.put(eq("student:uuid-001"), eq(responseDTO))).thenReturn(Mono.empty());

        StepVerifier.create(studentUseCase.update("uuid-001", requestDTO))
                .expectNext(responseDTO)
                .verifyComplete();
    }

    @Test
    @DisplayName("delete: deletes existing student and evicts cache")
    void delete_success() {
        when(repositoryPort.existsById("uuid-001")).thenReturn(Mono.just(true));
        when(repositoryPort.deleteById("uuid-001")).thenReturn(Mono.empty());
        when(cachePort.evict("student:uuid-001")).thenReturn(Mono.empty());

        StepVerifier.create(studentUseCase.delete("uuid-001"))
                .verifyComplete();
    }

    @Test
    @DisplayName("delete: fails when student does not exist")
    void delete_notFound() {
        when(repositoryPort.existsById("uuid-404")).thenReturn(Mono.just(false));

        StepVerifier.create(studentUseCase.delete("uuid-404"))
                .expectErrorSatisfies(ex -> {
                    assertThat(ex).isInstanceOf(StudentNotFoundException.class);
                    assertThat(ex.getMessage()).contains("uuid-404");
                })
                .verify();
    }

    @Test
    @DisplayName("delete: maps infra errors using onErrorResume")
    void delete_infraError_mappedToDatabaseUnavailable() {
        when(repositoryPort.existsById("uuid-001"))
                .thenReturn(Mono.error(new DataAccessResourceFailureException("db down")));

        StepVerifier.create(studentUseCase.delete("uuid-001"))
                .expectError(DatabaseUnavailableException.class)
                .verify();
    }
}

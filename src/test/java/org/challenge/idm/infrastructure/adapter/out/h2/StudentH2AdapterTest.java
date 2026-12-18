package org.challenge.idm.infrastructure.adapter.out.h2;

import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.model.StudentStatus;
import org.challenge.idm.infrastructure.adapter.out.h2.entity.StudentEntity;
import org.challenge.idm.infrastructure.adapter.out.h2.repository.StudentR2dbcRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentH2AdapterTest {

    @Mock
    private StudentR2dbcRepository repository;

    @InjectMocks
    private StudentH2Adapter adapter;

    @Test
    @DisplayName("given id when existsById then delegates to repository")
    void givenId_whenExistsById_thenDelegatesToRepository() {
        when(repository.existsById("id-1")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsById("id-1"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    @DisplayName("given student when save then maps entity back to domain")
    void givenStudent_whenSave_thenMapsEntityBackToDomain() {
        Student student = new Student("id-1", "Juan", "Perez", StudentStatus.ACTIVO, 20);
        StudentEntity savedEntity = new StudentEntity("id-1", "Juan", "Perez", "ACTIVO", 20);
        when(repository.save(any(StudentEntity.class))).thenReturn(Mono.just(savedEntity));

        StepVerifier.create(adapter.save(student))
                .expectNext(new Student("id-1", "Juan", "Perez", StudentStatus.ACTIVO, 20))
                .verifyComplete();
    }

    @Test
    @DisplayName("given id when findById then maps entity to domain")
    void givenId_whenFindById_thenMapsEntityToDomain() {
        StudentEntity entity = new StudentEntity("id-1", "Juan", "Perez", "ACTIVO", 20);
        when(repository.findById("id-1")).thenReturn(Mono.just(entity));

        StepVerifier.create(adapter.findById("id-1"))
                .expectNext(new Student("id-1", "Juan", "Perez", StudentStatus.ACTIVO, 20))
                .verifyComplete();
    }

    @Test
    @DisplayName("given status when findByStatus then delegates with status name")
    void givenStatus_whenFindByStatus_thenDelegatesWithStatusName() {
        StudentEntity entity = new StudentEntity("id-1", "Juan", "Perez", "INACTIVO", 21);
        when(repository.findByEstado("INACTIVO")).thenReturn(Flux.just(entity));

        StepVerifier.create(adapter.findByStatus(StudentStatus.INACTIVO))
                .expectNext(new Student("id-1", "Juan", "Perez", StudentStatus.INACTIVO, 21))
                .verifyComplete();
    }

    @Test
    @DisplayName("given repository data when findAll then maps all to domain")
    void givenRepositoryData_whenFindAll_thenMapsAllToDomain() {
        when(repository.findAll()).thenReturn(Flux.just(
                new StudentEntity("id-1", "Juan", "Perez", "ACTIVO", 20),
                new StudentEntity("id-2", "Ana", "Lopez", "INACTIVO", 22)
        ));

        StepVerifier.create(adapter.findAll())
                .expectNext(new Student("id-1", "Juan", "Perez", StudentStatus.ACTIVO, 20))
                .expectNext(new Student("id-2", "Ana", "Lopez", StudentStatus.INACTIVO, 22))
                .verifyComplete();
    }

    @Test
    @DisplayName("given student when update then executes query and returns input student")
    void givenStudent_whenUpdate_thenExecutesQueryAndReturnsInputStudent() {
        Student student = new Student("id-1", "Juan", "Perez", StudentStatus.INACTIVO, 21);
        when(repository.updateStudent("id-1", "Juan", "Perez", "INACTIVO", 21)).thenReturn(Mono.just(0));

        StepVerifier.create(adapter.update(student))
                .expectNext(student)
                .verifyComplete();

        verify(repository).updateStudent("id-1", "Juan", "Perez", "INACTIVO", 21);
    }

    @Test
    @DisplayName("given id when delete then delegates to repository")
    void givenId_whenDelete_thenDelegatesToRepository() {
        when(repository.deleteById("id-1")).thenReturn(Mono.empty());

        StepVerifier.create(adapter.deleteById("id-1"))
                .verifyComplete();
    }
}

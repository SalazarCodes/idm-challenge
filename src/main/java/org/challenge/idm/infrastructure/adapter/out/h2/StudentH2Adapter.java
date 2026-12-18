package org.challenge.idm.infrastructure.adapter.out.h2;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.model.StudentStatus;
import org.challenge.idm.domain.port.out.StudentRepositoryPort;
import org.challenge.idm.infrastructure.adapter.out.h2.entity.StudentEntity;
import org.challenge.idm.infrastructure.adapter.out.h2.repository.StudentR2dbcRepository;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Output adapter that implements persistence in H2 (in-memory database).
 *
 * Flow:
 *   Student [domain] → StudentEntity [R2DBC] → H2 in memory
 *   StudentEntity [R2DBC] → Student [domain]
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class StudentH2Adapter implements StudentRepositoryPort {

    private final StudentR2dbcRepository repository;

    @Override
    public Mono<Boolean> existsById(String id) {
        log.debug("H2 — checking if student with id exists: {}", id);
        return repository.existsById(id);
    }

    @Override
    public Mono<Student> save(Student student) {
        log.info("H2 — saving student with id: {}", student.id());
        StudentEntity entity = toEntity(student);
        return repository.save(entity)
                .map(this::toDomain)
                .doOnSuccess(e -> log.info("H2 — student saved successfully: {}", e.id()))
                .doOnError(e -> log.error("H2 — error saving student: {}", e.getMessage()));
    }

    @Override
    public Mono<Student> findById(String id) {
        return repository.findById(id).map(this::toDomain);
    }

    @Override
    public Flux<Student> findAll() {
        return repository.findAll().map(this::toDomain);
    }

    @Override
    public Flux<Student> findByStatus(StudentStatus status) {
        log.info("H2 — fetching students by status: {}", status);
        return repository.findByEstado(status.name())
                .map(this::toDomain)
                .doOnComplete(() -> log.info("H2 — active students query completed"))
                .doOnError(e -> log.error("H2 — error fetching active students: {}", e.getMessage()));
    }

    @Override
    public Mono<Student> update(Student student) {
        return repository.updateStudent(
                        student.id(),
                        student.nombre(),
                        student.apellido(),
                        student.estado().name(),
                        student.edad()
                )
                .thenReturn(student);
    }

    @Override
    public Mono<Void> deleteById(String id) {
        return repository.deleteById(id);
    }

    // ===== Mappers internos del adapter =====

    private StudentEntity toEntity(Student student) {
        return new StudentEntity(
                student.id(),
                student.nombre(),
                student.apellido(),
                student.estado().name(),
                student.edad()
        );
    }

    private Student toDomain(StudentEntity entity) {
        return new Student(
                entity.getId(),
                entity.getNombre(),
                entity.getApellido(),
                StudentStatus.valueOf(entity.getEstado()),
                entity.getEdad()
        );
    }
}

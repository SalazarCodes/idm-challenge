package org.challenge.idm.domain.port.out;

import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.model.StudentStatus;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Output port (Repository Port) for student persistence.
 * Abstracts the database technology from the domain.
 */
public interface StudentRepositoryPort {

    Mono<Boolean> existsById(String id);

    Mono<Student> save(Student student);

    Mono<Student> findById(String id);

    Flux<Student> findAll();

    Flux<Student> findByStatus(StudentStatus status);

    Mono<Student> update(Student student);

    Mono<Void> deleteById(String id);
}

package org.challenge.idm.application.strategy;

import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.port.out.StudentRepositoryPort;
import reactor.core.publisher.Flux;

public interface StudentSearchStrategy {

    boolean supports(String filter);

    Flux<Student> search(StudentRepositoryPort repositoryPort);
}

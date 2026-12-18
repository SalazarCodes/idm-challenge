package org.challenge.idm.application.strategy;

import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.port.out.StudentRepositoryPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class AllStudentsSearchStrategy implements StudentSearchStrategy {

    @Override
    public boolean supports(String filter) {
        return filter == null || filter.isBlank();
    }

    @Override
    public Flux<Student> search(StudentRepositoryPort repositoryPort) {
        return repositoryPort.findAll();
    }
}

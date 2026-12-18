package org.challenge.idm.application.strategy;

import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.model.StudentStatus;
import org.challenge.idm.domain.port.out.StudentRepositoryPort;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class InactiveStudentsSearchStrategy implements StudentSearchStrategy {

    @Override
    public boolean supports(String filter) {
        return "INACTIVO".equalsIgnoreCase(filter);
    }

    @Override
    public Flux<Student> search(StudentRepositoryPort repositoryPort) {
        return repositoryPort.findByStatus(StudentStatus.INACTIVO);
    }
}

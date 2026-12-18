package org.challenge.idm.application.strategy;

import lombok.RequiredArgsConstructor;
import org.challenge.idm.domain.exception.InvalidStudentFilterException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class StudentSearchStrategyFactory {

    private final List<StudentSearchStrategy> strategies;

    public StudentSearchStrategy resolve(String filter) {
        return strategies.stream()
                .filter(strategy -> strategy.supports(filter))
                .findFirst()
                .orElseThrow(() -> new InvalidStudentFilterException(filter));
    }
}

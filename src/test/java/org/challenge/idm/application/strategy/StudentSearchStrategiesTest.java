package org.challenge.idm.application.strategy;

import org.challenge.idm.domain.model.Student;
import org.challenge.idm.domain.model.StudentStatus;
import org.challenge.idm.domain.port.out.StudentRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentSearchStrategiesTest {

    @Mock
    private StudentRepositoryPort repositoryPort;

    @Test
    @DisplayName("given activo filter when active strategy then supports and searches active students")
    void givenActivoFilter_whenActiveStrategy_thenSupportsAndSearchesActiveStudents() {
        ActiveStudentsSearchStrategy strategy = new ActiveStudentsSearchStrategy();
        Student active = new Student("id-1", "Juan", "Perez", StudentStatus.ACTIVO, 20);
        when(repositoryPort.findByStatus(StudentStatus.ACTIVO)).thenReturn(Flux.just(active));

        StepVerifier.create(strategy.search(repositoryPort))
                .expectNext(active)
                .verifyComplete();

        verify(repositoryPort).findByStatus(StudentStatus.ACTIVO);
        org.assertj.core.api.Assertions.assertThat(strategy.supports("activo")).isTrue();
    }

    @Test
    @DisplayName("given inactivo filter when inactive strategy then supports and searches inactive students")
    void givenInactivoFilter_whenInactiveStrategy_thenSupportsAndSearchesInactiveStudents() {
        InactiveStudentsSearchStrategy strategy = new InactiveStudentsSearchStrategy();
        Student inactive = new Student("id-1", "Juan", "Perez", StudentStatus.INACTIVO, 20);
        when(repositoryPort.findByStatus(StudentStatus.INACTIVO)).thenReturn(Flux.just(inactive));

        StepVerifier.create(strategy.search(repositoryPort))
                .expectNext(inactive)
                .verifyComplete();

        verify(repositoryPort).findByStatus(StudentStatus.INACTIVO);
        org.assertj.core.api.Assertions.assertThat(strategy.supports("INACTIVO")).isTrue();
    }

    @Test
    @DisplayName("given blank filter when all strategy then supports and searches all students")
    void givenBlankFilter_whenAllStrategy_thenSupportsAndSearchesAllStudents() {
        AllStudentsSearchStrategy strategy = new AllStudentsSearchStrategy();
        Student student = new Student("id-1", "Juan", "Perez", StudentStatus.ACTIVO, 20);
        when(repositoryPort.findAll()).thenReturn(Flux.just(student));

        StepVerifier.create(strategy.search(repositoryPort))
                .expectNext(student)
                .verifyComplete();

        verify(repositoryPort).findAll();
        org.assertj.core.api.Assertions.assertThat(strategy.supports("   ")).isTrue();
        org.assertj.core.api.Assertions.assertThat(strategy.supports(null)).isTrue();
    }
}


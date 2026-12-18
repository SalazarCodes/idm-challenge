package org.challenge.idm.application.strategy;

import org.challenge.idm.domain.exception.InvalidStudentFilterException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentSearchStrategyFactoryTest {

    @Mock
    private StudentSearchStrategy firstStrategy;
    @Mock
    private StudentSearchStrategy secondStrategy;

    @Test
    @DisplayName("given filter when one strategy supports then resolves matching strategy")
    void givenFilter_whenOneStrategySupports_thenResolvesMatchingStrategy() {
        when(firstStrategy.supports("ACTIVO")).thenReturn(false);
        when(secondStrategy.supports("ACTIVO")).thenReturn(true);
        StudentSearchStrategyFactory factory = new StudentSearchStrategyFactory(List.of(firstStrategy, secondStrategy));

        StudentSearchStrategy resolved = factory.resolve("ACTIVO");

        assertThat(resolved).isSameAs(secondStrategy);
    }

    @Test
    @DisplayName("given filter when no strategy supports then throws invalid filter exception")
    void givenFilter_whenNoStrategySupports_thenThrowsInvalidFilterException() {
        when(firstStrategy.supports("DESCONOCIDO")).thenReturn(false);
        when(secondStrategy.supports("DESCONOCIDO")).thenReturn(false);
        StudentSearchStrategyFactory factory = new StudentSearchStrategyFactory(List.of(firstStrategy, secondStrategy));

        assertThatThrownBy(() -> factory.resolve("DESCONOCIDO"))
                .isInstanceOf(InvalidStudentFilterException.class)
                .hasMessageContaining("DESCONOCIDO");
    }
}


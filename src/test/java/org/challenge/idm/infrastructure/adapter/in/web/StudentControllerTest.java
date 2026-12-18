package org.challenge.idm.infrastructure.adapter.in.web;

import org.challenge.idm.application.dto.StudentRequestDTO;
import org.challenge.idm.application.dto.StudentResponseDTO;
import org.challenge.idm.domain.exception.StudentNotFoundException;
import org.challenge.idm.domain.port.in.StudentUseCase;
import org.challenge.idm.infrastructure.adapter.in.web.mapper.StudentRequestMapper;
import org.challenge.idm.infrastructure.adapter.in.web.mapper.StudentResponseMapper;
import org.challenge.idm.infrastructure.adapter.in.web.model.StudentRequest;
import org.challenge.idm.infrastructure.adapter.in.web.model.StudentResponse;
import org.challenge.idm.infrastructure.config.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveSecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.reactive.ReactiveUserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(
        controllers = StudentController.class,
        excludeAutoConfiguration = {
                ReactiveSecurityAutoConfiguration.class,
                ReactiveUserDetailsServiceAutoConfiguration.class
        }
)
@Import({StudentRequestMapper.class, StudentResponseMapper.class, GlobalExceptionHandler.class})
@DisplayName("Unit tests: StudentController")
class StudentControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private StudentUseCase studentUseCase;

    @MockitoBean
    private StudentRequestMapper studentRequestMapper;

    @MockitoBean
    private StudentResponseMapper studentResponseMapper;

    @Test
    @DisplayName("POST /api/v1/alumnos returns 201 with body")
    void create_returns201() {
        StudentRequest request = new StudentRequest(null, "Juan", "Perez", "ACTIVO", 20);
        StudentRequestDTO requestDTO = new StudentRequestDTO(null, "Juan", "Perez", "ACTIVO", 20);
        StudentResponseDTO responseDTO = new StudentResponseDTO("uuid-001", "Juan", "Perez", "ACTIVO", 20);
        StudentResponse response = new StudentResponse("uuid-001", "Juan", "Perez", "ACTIVO", 20);

        when(studentRequestMapper.toDto(any(StudentRequest.class))).thenReturn(requestDTO);
        when(studentUseCase.create(any(StudentRequestDTO.class))).thenReturn(Mono.just(responseDTO));
        when(studentResponseMapper.toResponse(responseDTO)).thenReturn(response);

        webTestClient.post()
                .uri("/api/v1/alumnos")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo("uuid-001");
    }

    @Test
    @DisplayName("GET /api/v1/alumnos/{id} returns 404 when missing")
    void findById_notFound_returns404() {
        when(studentUseCase.findById("uuid-404"))
                .thenReturn(Mono.error(new StudentNotFoundException("uuid-404")));

        webTestClient.get()
                .uri("/api/v1/alumnos/uuid-404")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    @DisplayName("GET /api/v1/alumnos returns 200 with list")
    void list_returns200() {
        StudentResponseDTO responseDTO = new StudentResponseDTO("uuid-001", "Juan", "Perez", "ACTIVO", 20);
        StudentResponse response = new StudentResponse("uuid-001", "Juan", "Perez", "ACTIVO", 20);

        when(studentUseCase.findByFilter("ACTIVO")).thenReturn(Flux.just(responseDTO));
        when(studentResponseMapper.toResponse(responseDTO)).thenReturn(response);

        webTestClient.get()
                .uri(uriBuilder -> uriBuilder.path("/api/v1/alumnos").queryParam("estado", "ACTIVO").build())
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(StudentResponse.class)
                .hasSize(1);
    }

    @Test
    @DisplayName("PUT /api/v1/alumnos/{id} returns 200")
    void update_returns200() {
        StudentRequest request = new StudentRequest(null, "Juan", "Perez", "INACTIVO", 21);
        StudentRequestDTO requestDTO = new StudentRequestDTO(null, "Juan", "Perez", "INACTIVO", 21);
        StudentResponseDTO responseDTO = new StudentResponseDTO("uuid-001", "Juan", "Perez", "INACTIVO", 21);
        StudentResponse response = new StudentResponse("uuid-001", "Juan", "Perez", "INACTIVO", 21);

        when(studentRequestMapper.toDto(any(StudentRequest.class))).thenReturn(requestDTO);
        when(studentUseCase.update("uuid-001", requestDTO)).thenReturn(Mono.just(responseDTO));
        when(studentResponseMapper.toResponse(responseDTO)).thenReturn(response);

        webTestClient.put()
                .uri("/api/v1/alumnos/uuid-001")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.estado").isEqualTo("INACTIVO");
    }

    @Test
    @DisplayName("DELETE /api/v1/alumnos/{id} returns 204")
    void delete_returns204() {
        when(studentUseCase.delete("uuid-001")).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/v1/alumnos/uuid-001")
                .exchange()
                .expectStatus().isNoContent();
    }
}

package org.challenge.idm.infrastructure.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.challenge.idm.application.dto.StudentRequestDTO;
import org.challenge.idm.domain.port.in.StudentUseCase;
import org.challenge.idm.infrastructure.adapter.in.web.mapper.StudentRequestMapper;
import org.challenge.idm.infrastructure.adapter.in.web.mapper.StudentResponseMapper;
import org.challenge.idm.infrastructure.adapter.in.web.model.StudentRequest;
import org.challenge.idm.infrastructure.adapter.in.web.model.StudentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/**
 * Input adapter: Reactive REST Controller for student management.
 * Documented with OpenAPI 3. Receives web entities and delegates to input port (UseCase).
 *
 * Layer flow:
 *   [POST] StudentRequest (web) → (StudentRequestMapper) → StudentRequestDTO (app) → UseCase → Student (domain)
 *   [GET]  UseCase returns StudentResponseDTO (app) → (StudentResponseMapper) → StudentResponse (web)
 */
@RestController
@RequestMapping("/api/v1/alumnos")
@Tag(name = "Students", description = "Reactive API for student management - IDM")
@Slf4j
@RequiredArgsConstructor
public class StudentController {

    private final StudentUseCase studentUseCase;
    private final StudentRequestMapper studentRequestMapper;
    private final StudentResponseMapper studentResponseMapper;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Create a student",
            description = "Registers a new student in the system validating all fields."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student saved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input data",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "A student with that ID already exists",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "503", description = "Database unavailable",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Mono<StudentResponse> create(@Valid @RequestBody StudentRequest request) {
        StudentRequestDTO dto = studentRequestMapper.toDto(request);
        return studentUseCase.create(dto)
                .map(studentResponseMapper::toResponse);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "List students",
            description = "Returns students filtered by optional estado query param (ACTIVO or INACTIVO). " +
                    "If estado is omitted, returns all students."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of active students retrieved successfully",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = StudentResponse.class)))),
            @ApiResponse(responseCode = "503", description = "Database unavailable",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Flux<StudentResponse> find(@RequestParam(required = false) String estado) {
        return studentUseCase.findByFilter(estado)
                .map(studentResponseMapper::toResponse);
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get student by id")
    public Mono<StudentResponse> findById(@PathVariable String id) {
        return studentUseCase.findById(id).map(studentResponseMapper::toResponse);
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update student by id")
    public Mono<StudentResponse> update(@PathVariable String id, @Valid @RequestBody StudentRequest request) {
        StudentRequestDTO dto = studentRequestMapper.toDto(request);
        return studentUseCase.update(id, dto).map(studentResponseMapper::toResponse);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete student by id")
    public Mono<Void> delete(@PathVariable String id) {
        return studentUseCase.delete(id);
    }

    @Schema(description = "Estructura estándar de respuesta de error")
    record ErrorResponse(
            @Schema(description = "Momento del error", example = "2026-04-17T10:30:00")
            String timestamp,
            @Schema(description = "Código HTTP", example = "409")
            int status,
            @Schema(description = "Tipo de error", example = "Conflict")
            String error,
            @Schema(description = "Mensaje descriptivo del error")
            String message
    ) {
    }
}

package org.challenge.idm.infrastructure.adapter.in.web.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * HTTP input entity for infrastructure layer (web).
 * Represents what the client sends, decoupled from application DTO.
 * Uses Java 21 record.
 */
@Schema(description = "Input data to register a new student")
public record StudentRequest(

        @Schema(description = "Student ID (optional, auto-generated if not sent)", example = "my-custom-id")
        String id,

        @Schema(description = "Student name", example = "Juan")
        @NotBlank(message = "Name is required and cannot be empty")
        @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]+$", message = "Name can only contain letters")
        String nombre,

        @Schema(description = "Student last name", example = "Pérez")
        @NotBlank(message = "Last name is required and cannot be empty")
        @Pattern(regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ ]+$", message = "Last name can only contain letters")
        String apellido,

        @Schema(description = "Student status: ACTIVO or INACTIVO", example = "ACTIVO")
        @NotNull(message = "Status is required")
        @Pattern(regexp = "^(ACTIVO|INACTIVO)$", message = "Status must be ACTIVO or INACTIVO")
        String estado,

        @Schema(description = "Student age (between 1 and 120)", example = "20")
        @NotNull(message = "Age is required")
        @Min(value = 1, message = "Age must be greater than 0")
        @Max(value = 120, message = "Age cannot be greater than 120")
        Integer edad
) {
}

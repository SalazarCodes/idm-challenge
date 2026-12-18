package org.challenge.idm.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/**
 * Input DTO for student creation.
 * Uses Java 21 record with Jakarta Validation constraints.
 */
@Schema(description = "Input data to register a new student")
public record StudentRequestDTO(

        @Schema(description = "Student ID (optional, auto-generated if not sent)", example = "my-custom-id")
        String id,

        @Schema(description = "Student name", example = "Juan")
        @NotBlank(message = "Name is required and cannot be empty")
        String nombre,

        @Schema(description = "Student last name", example = "Pérez")
        @NotBlank(message = "Last name is required and cannot be empty")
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

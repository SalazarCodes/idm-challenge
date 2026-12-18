package org.challenge.idm.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Output DTO for student response.
 * Uses Java 21 record.
 */
@Schema(description = "Response data of a student")
public record StudentResponseDTO(

        @Schema(description = "Student unique identifier", example = "550e8400-e29b-41d4-a716-446655440000")
        String id,

        @Schema(description = "Student name", example = "Juan")
        String nombre,

        @Schema(description = "Student last name", example = "Pérez")
        String apellido,

        @Schema(description = "Student status", example = "ACTIVO")
        String estado,

        @Schema(description = "Student age", example = "20")
        Integer edad
) {
}


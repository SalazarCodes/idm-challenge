package org.challenge.idm.infrastructure.adapter.in.web.model;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * HTTP response entity for infrastructure layer (web).
 * Represents what the client receives, decoupled from application DTO.
 * Uses Java 21 record.
 */
@Schema(description = "HTTP response of a student")
public record StudentResponse(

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


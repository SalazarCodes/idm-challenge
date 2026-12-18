package org.challenge.idm.domain.model;

/**
 * Entidad de dominio Student representada como Java 21 Record.
 */
public record Student(
        String id,
        String nombre,
        String apellido,
        StudentStatus estado,
        Integer edad) {
}


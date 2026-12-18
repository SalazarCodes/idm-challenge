package org.challenge.idm.domain.exception;

/**
 * Exception thrown when attempting to register a student with an already existing ID.
 */
public class DuplicateStudentException extends RuntimeException {

    public DuplicateStudentException(String id) {
        super("Unable to save: student with id [" + id + "] already exists");
    }
}


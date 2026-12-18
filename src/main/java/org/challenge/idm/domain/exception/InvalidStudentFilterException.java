package org.challenge.idm.domain.exception;

public class InvalidStudentFilterException extends RuntimeException {

    public InvalidStudentFilterException(String filter) {
        super("Unsupported student filter [" + filter + "]. Allowed values: ACTIVO, INACTIVO or empty.");
    }
}

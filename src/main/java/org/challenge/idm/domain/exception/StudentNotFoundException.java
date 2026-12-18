package org.challenge.idm.domain.exception;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String id) {
        super("Student with id [" + id + "] was not found");
    }
}

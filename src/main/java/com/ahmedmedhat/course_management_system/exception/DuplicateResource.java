package com.ahmedmedhat.course_management_system.exception;

public class DuplicateResource extends RuntimeException {
    public DuplicateResource(String message) {
        super(message);
    }
}

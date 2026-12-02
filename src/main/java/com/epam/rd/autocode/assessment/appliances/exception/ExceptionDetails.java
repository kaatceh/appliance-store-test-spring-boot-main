package com.epam.rd.autocode.assessment.appliances.exception;

import java.util.NoSuchElementException;

public final class ExceptionDetails {

    private ExceptionDetails() {
    }

    public static class ResourceNotFoundException extends NoSuchElementException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }

    public static class InvalidRequestException extends IllegalArgumentException {
        public InvalidRequestException(String message) {
            super(message);
        }
    }

    public static class DuplicateResourceException extends RuntimeException {
        public DuplicateResourceException(String message) {
            super(message);
        }
    }

    public static class OperationNotAllowedException extends IllegalStateException {
        public OperationNotAllowedException(String message) {
            super(message);
        }
    }
}
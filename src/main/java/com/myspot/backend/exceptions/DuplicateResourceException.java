package com.myspot.backend.exceptions;

public class DuplicateResourceException extends RuntimeException {
    public DuplicateResourceException(String message) {
        super(message);
    }
}

/**
 * Invalid Credentials Exception
 */

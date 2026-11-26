package com.tcs.organizerverification.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class VerificationNotFoundException extends ResourceNotFoundException {
    public VerificationNotFoundException(String message) {
        super(message);
    }
}

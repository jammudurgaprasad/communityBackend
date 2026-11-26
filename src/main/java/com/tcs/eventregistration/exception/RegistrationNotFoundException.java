package com.tcs.eventregistration.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class RegistrationNotFoundException extends ResourceNotFoundException {
    public RegistrationNotFoundException(String message) {
        super(message);
    }
}

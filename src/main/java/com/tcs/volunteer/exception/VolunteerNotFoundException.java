package com.tcs.volunteer.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class VolunteerNotFoundException extends ResourceNotFoundException {
    public VolunteerNotFoundException(String message) {
        super(message);
    }
}

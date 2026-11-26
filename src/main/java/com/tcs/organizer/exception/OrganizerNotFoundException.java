package com.tcs.organizer.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class OrganizerNotFoundException extends ResourceNotFoundException {
    public OrganizerNotFoundException(String message) {
        super(message);
    }
}

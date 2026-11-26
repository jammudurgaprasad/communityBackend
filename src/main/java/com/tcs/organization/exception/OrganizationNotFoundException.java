package com.tcs.organization.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class OrganizationNotFoundException extends ResourceNotFoundException {
    public OrganizationNotFoundException(String message) {
        super(message);
    }
}

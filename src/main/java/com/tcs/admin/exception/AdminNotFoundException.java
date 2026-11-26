package com.tcs.admin.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class AdminNotFoundException extends ResourceNotFoundException {
    public AdminNotFoundException(String message) {
        super(message);
    }
}

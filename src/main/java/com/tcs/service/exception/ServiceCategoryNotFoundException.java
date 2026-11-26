package com.tcs.service.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class ServiceCategoryNotFoundException extends ResourceNotFoundException {
    public ServiceCategoryNotFoundException(String message) {
        super(message);
    }
}

package com.tcs.report.exception;

import com.tcs.exception.exception.ResourceNotFoundException;

public class ReportNotFoundException extends ResourceNotFoundException {
    public ReportNotFoundException(String message) {
        super(message);
    }
}

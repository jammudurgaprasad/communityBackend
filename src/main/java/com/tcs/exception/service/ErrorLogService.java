package com.tcs.exception.service;

import com.tcs.exception.entity.ErrorDetails;
import com.tcs.exception.repository.ErrorLogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ErrorLogService {
    private final ErrorLogRepository errorLogRepository;

    public ErrorLogService(ErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    public void logError(int status, String error, String message, String path) {
        ErrorDetails details = new ErrorDetails(null, status, error, message, path);
        errorLogRepository.save(details);
    }

    public List<ErrorDetails> getAllErrors() {
        return errorLogRepository.findAll();
    }
}

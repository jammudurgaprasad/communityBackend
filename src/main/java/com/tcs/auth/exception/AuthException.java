package com.tcs.auth.exception;

import com.tcs.exception.exception.UnauthorizedException;

public class AuthException extends UnauthorizedException {
    public AuthException(String message) {
        super(message);
    }
}

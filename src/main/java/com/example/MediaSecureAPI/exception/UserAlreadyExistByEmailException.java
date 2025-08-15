package com.example.MediaSecureAPI.exception;

public class UserAlreadyExistByEmailException extends RuntimeException {
    public UserAlreadyExistByEmailException(String message) {
        super(message);
    }
}

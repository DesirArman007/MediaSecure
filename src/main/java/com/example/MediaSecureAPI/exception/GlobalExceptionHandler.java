package com.example.MediaSecureAPI.exception;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistByEmailException.class)
    public ResponseEntity<Map<String,String>> handleUserAlreadyExistByEmailException (UserAlreadyExistByEmailException ex){

        log.warn("User already exist with email {}",ex.getMessage());
        Map<String,String> errors = new HashMap<>();

        errors.put("message","Email already exists");

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);

    }

    @ExceptionHandler(MediaNotFoundException.class)
    public ResponseEntity<Map<String,String>> handleMediaNotFoundException (MediaNotFoundException ex){
        log.warn("Media not found with id  {}",ex.getMessage());
        Map<String,String> errors = new HashMap<>();

        errors.put("message", "The requested media resource does not exist.");

        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
}

package com.cloudcampus.backend.controller;

import com.cloudcampus.backend.service.DuplicateEmailException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = CandidateController.class)
public class RegistrationErrors {
    @ExceptionHandler(DuplicateEmailException.class)
    public ProblemDetail duplicateEmail() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Email already registered");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail invalidFields() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Check the registration fields");
    }
}

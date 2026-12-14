package com.aneesh.service;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** The one place where business errors get a status code. */
@RestControllerAdvice
public class ServiceErrors {

    @ExceptionHandler
    ProblemDetail notFound(EventNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, e);
    }

    @ExceptionHandler
    ProblemDetail taken(VenueTakenException e) {
        return problem(HttpStatus.CONFLICT, e);
    }

    @ExceptionHandler
    ProblemDetail invalid(InvalidEventException e) {
        return problem(HttpStatus.UNPROCESSABLE_CONTENT, e);
    }

    private static ProblemDetail problem(
            HttpStatus status, RuntimeException e) {
        return ProblemDetail.forStatusAndDetail(
                status, e.getMessage());
    }
}

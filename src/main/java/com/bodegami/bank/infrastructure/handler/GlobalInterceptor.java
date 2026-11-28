package com.bodegami.bank.infrastructure.handler;

import com.bodegami.bank.infrastructure.handler.dto.StandardError;
import com.bodegami.bank.infrastructure.handler.dto.ValidationError;
import com.bodegami.bank.infrastructure.handler.exception.RegistrationViolation;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalInterceptor {

    private static final HttpStatus BAD_REQUEST = HttpStatus.BAD_REQUEST;
    private static final HttpStatus UNPROCESSABLE_CONTENT = HttpStatus.UNPROCESSABLE_CONTENT;

    @ExceptionHandler(exception = MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> validationException(MethodArgumentNotValidException ex,
                                                               HttpServletRequest request) {
        var err = new ValidationError();
        err.setTimestamp(Instant.now());
        err.setStatus(BAD_REQUEST.value());
        err.setError("Validation exception");
        err.setMessage("Bad Request");
        err.setPath(request.getRequestURI());

        for (FieldError f : ex.getBindingResult().getFieldErrors()) {
            err.addError(f.getField(), f.getDefaultMessage());
        }

        return ResponseEntity.status(BAD_REQUEST).body(err);
    }

    @ExceptionHandler(exception = RegistrationViolation.class)
    public ResponseEntity<StandardError> uniqueEmailViolation(RegistrationViolation ex,
                                                              HttpServletRequest request) {
        var err = new StandardError();
        err.setTimestamp(Instant.now());
        err.setStatus(UNPROCESSABLE_CONTENT.value());
        err.setError("Data Integrity Violation");
        err.setMessage(ex.getMessage());
        err.setPath(request.getRequestURI());

        return ResponseEntity.status(UNPROCESSABLE_CONTENT).body(err);
    }
}

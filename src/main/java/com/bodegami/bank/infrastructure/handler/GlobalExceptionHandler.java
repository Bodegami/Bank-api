package com.bodegami.bank.infrastructure.handler;

import com.bodegami.bank.core.exception.InvalidEmailException;
import com.bodegami.bank.core.exception.InvalidPasswordException;
import com.bodegami.bank.infrastructure.handler.dto.StandardError;
import com.bodegami.bank.infrastructure.handler.dto.ValidationError;
import com.bodegami.bank.core.exception.EmailAlreadyRegisteredException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final HttpStatus BAD_REQUEST = HttpStatus.BAD_REQUEST;
    private static final HttpStatus CONFLICT = HttpStatus.CONFLICT;

    @ExceptionHandler(exception = MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> invalidInputValidation(MethodArgumentNotValidException ex,
                                                               HttpServletRequest request) {
        var err = new ValidationError();
        err.setTimestamp(Instant.now());
        err.setStatus(BAD_REQUEST.value());
        err.setError("Invalid parameters");
        err.setMessage("Bad Request");
        err.setPath(request.getRequestURI());

        for (FieldError f : ex.getBindingResult().getFieldErrors()) {
            err.addError(f.getField(), f.getDefaultMessage());
        }

        return ResponseEntity.status(BAD_REQUEST).body(err);
    }

    @ExceptionHandler(exception = EmailAlreadyRegisteredException.class)
    public ResponseEntity<StandardError> emailAlreadyRegisteredViolation(EmailAlreadyRegisteredException ex,
                                                              HttpServletRequest request) {
        var err = new StandardError();
        err.setTimestamp(Instant.now());
        err.setStatus(CONFLICT.value());
        err.setError("Email already exists!");
        err.setMessage(ex.getMessage());
        err.setPath(request.getRequestURI());

        return ResponseEntity.status(CONFLICT).body(err);
    }

    @ExceptionHandler(exception = InvalidPasswordException.class)
    public ResponseEntity<StandardError> invalidPasswordViolation(InvalidPasswordException ex,
                                                                  HttpServletRequest request) {
        var err = new StandardError();
        err.setTimestamp(Instant.now());
        err.setStatus(BAD_REQUEST.value());
        err.setError("Invalid password!");
        err.setMessage(ex.getMessage());
        err.setPath(request.getRequestURI());

        return ResponseEntity.status(BAD_REQUEST).body(err);
    }

    @ExceptionHandler(exception = InvalidEmailException.class)
    public ResponseEntity<StandardError> invalidEmailViolation(InvalidEmailException ex,
                                                               HttpServletRequest request) {
        var err = new StandardError();
        err.setTimestamp(Instant.now());
        err.setStatus(BAD_REQUEST.value());
        err.setError("Invalid email!");
        err.setMessage(ex.getMessage());
        err.setPath(request.getRequestURI());

        return ResponseEntity.status(BAD_REQUEST).body(err);
    }
}

package com.finstuff.repository.exception;

import com.finstuff.repository.dto.ErrorResponseDTO;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.*;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleEntityNotFoundException(
            EntityNotFoundException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "ENTITY_NOT_FOUND_EXCEPTION",
                "Failed to find entity: " + ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return new ResponseEntity<>(err, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataAccessException(
            DataAccessException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "DATA_ACCESS_EXCEPTION",
                "Failed to access data: " + ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        return new ResponseEntity<>(err, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(EmptyResultDataAccessException.class)
    public ResponseEntity<ErrorResponseDTO> handleEmptyResultDataAccessException(
            EmptyResultDataAccessException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "EMPTY_DATA_ACCESS_EXCEPTION",
                "No such data: " + ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );

        return new ResponseEntity<>(err, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DuplicateKeyException.class)
    public ResponseEntity<ErrorResponseDTO> handleDuplicateKeyException(
            DuplicateKeyException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "DUPLICATE_KEY_EXCEPTION",
                "Identity breaking: " + ex.getMessage(),
                HttpStatus.CONFLICT.value()
        );

        return new ResponseEntity<>(err, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDTO> handleDataIntegrityViolationException(
            DataIntegrityViolationException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "DATA_INTEGRITY_VIOLATION",
                "Database's constraints breaking: " + ex.getMessage(),
                HttpStatus.BAD_REQUEST.value()
        );

        return new ResponseEntity<>(err, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CannotAcquireLockException.class)
    public ResponseEntity<ErrorResponseDTO> handleCannotAcquireLockException(
            CannotAcquireLockException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "CANNOT_ACQUIRE_LOCK_EXCEPTION",
                "Could non acquire lock in database: " + ex.getMessage(),
                HttpStatus.SERVICE_UNAVAILABLE.value()
        );

        return new ResponseEntity<>(err, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(QueryTimeoutException.class)
    public ResponseEntity<ErrorResponseDTO> handleQueryTimeoutException(
            QueryTimeoutException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "QUERY_TIMEOUT_EXCEPTION",
                "SQL query execution timeout: " + ex.getMessage(),
                HttpStatus.GATEWAY_TIMEOUT.value()
        );

        return new ResponseEntity<>(err, HttpStatus.GATEWAY_TIMEOUT);
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponseDTO> handlePessimisticLockingFailureException(
            PessimisticLockingFailureException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "PESSIMISTIC_LOCK_FAILURE_EXCEPTION",
                "Pessimistic lock failure exception: " + ex.getMessage(),
                HttpStatus.SERVICE_UNAVAILABLE.value()
        );

        return new ResponseEntity<>(err, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(RedisConnectionFailureException.class)
    public ResponseEntity<ErrorResponseDTO> handleRedisConnectionFailureException(
            RedisConnectionFailureException ex
    ) {
        ErrorResponseDTO err = new ErrorResponseDTO(
                "REDIS_CONNECTION_FAILURE_EXCEPTION",
            "Could not connect to Redis: " + ex.getMessage(),
                HttpStatus.SERVICE_UNAVAILABLE.value()
        );

        return new ResponseEntity<>(err, HttpStatus.SERVICE_UNAVAILABLE);
    }
}
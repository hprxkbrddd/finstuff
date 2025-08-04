package com.finstuff.security2.exception.handler;

import com.finstuff.security2.dto.ErrorResponseDTO;
import io.jsonwebtoken.InvalidClaimException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class SecurityExceptionHandler {

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccessDeniedException(
            AccessDeniedException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "ACCESS_DENIED",
                "Lack of rights: "+ex.getMessage(),
                HttpStatus.FORBIDDEN.value()
        );

        return new ResponseEntity<>(err, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDTO> handleAuthenticationException(
            AuthenticationException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "AUTHENTICATION_EXCEPTION",
                "Wrong token: "+ex.getMessage(),
                HttpStatus.UNAUTHORIZED.value()
        );

        return new ResponseEntity<>(err, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(JwtValidationException.class)
    public ResponseEntity<ErrorResponseDTO> handleJwtValidationException(
            JwtValidationException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "JWT_VALIDATION_EXCEPTION",
                "Invalid JWT: "+ex.getMessage(),
                HttpStatus.UNAUTHORIZED.value()
        );

        return new ResponseEntity<>(err, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(InvalidClaimException.class)
    public ResponseEntity<ErrorResponseDTO> handleInvalidClaimException(
            InvalidClaimException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "INVALID_CLAIM_EXCEPTION",
                "Invalid JWT data: "+ex.getMessage(),
                HttpStatus.UNAUTHORIZED.value()
        );

        return new ResponseEntity<>(err, HttpStatus.UNAUTHORIZED);
    }
}

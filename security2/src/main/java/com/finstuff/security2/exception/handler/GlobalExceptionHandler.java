package com.finstuff.security2.exception.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.finstuff.security2.dto.ErrorResponseDTO;
import com.finstuff.security2.exception.exceptions.AccountNotFoundException;
import com.finstuff.security2.exception.exceptions.TransactionNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.reactive.function.client.WebClientRequestException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(JsonProcessingException.class)
    public ResponseEntity<ErrorResponseDTO> handleJsonProcessingException(
            JsonProcessingException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "JSON_PROCESSING_EXCEPTION",
                "Failed to process JSON: "+ex.getMessage() +"\n Method: "+ex.getStackTrace()[0].getMethodName(),
                HttpStatus.BAD_REQUEST.value()
        );

        return ResponseEntity.badRequest().body(err);
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleAccountNotFoundException(
            AccountNotFoundException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "ACCOUNT_NOT_FOUND_EXCEPTION",
                "Could not find account: "+ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );
        return new ResponseEntity<>(err, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    public ResponseEntity<ErrorResponseDTO> handleTransactionNotFoundException(
            TransactionNotFoundException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "TRANSACTION_NOT_FOUND_EXCEPTION",
                "Could not find transaction: "+ex.getMessage(),
                HttpStatus.NOT_FOUND.value()
        );
        return new ResponseEntity<>(err, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(WebClientRequestException.class)
    public ResponseEntity<ErrorResponseDTO> handleWebClientRequestException(
            WebClientRequestException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "SERVICE_UNAVAILABLE",
                "Could not access uri: "+ex.getUri(),
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );
        return new ResponseEntity<>(err, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}

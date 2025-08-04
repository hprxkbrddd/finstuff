package com.finstuff.security2.exception.handler;

import com.finstuff.security2.dto.ErrorResponseDTO;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.AmqpIOException;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.AmqpTimeoutException;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class RabbitMQExceptionHandler {

    @ExceptionHandler(AmqpConnectException.class)
    public ResponseEntity<ErrorResponseDTO> handleAmqpConnectException(
            AmqpConnectException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "AMQP_CONNECT_EXCEPTION",
                "Failed to connect to RabbitMQ: "+ex.getMessage(),
                HttpStatus.SERVICE_UNAVAILABLE.value()
        );

        return new ResponseEntity<>(err, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(AmqpIOException.class)
    public ResponseEntity<ErrorResponseDTO> handleAmqpIOException(
            AmqpIOException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "AMQP_IO_EXCEPTION",
                "Network exception while working with RabbitMQ: "+ex.getMessage(),
                HttpStatus.SERVICE_UNAVAILABLE.value()
        );

        return new ResponseEntity<>(err, HttpStatus.SERVICE_UNAVAILABLE);
    }

    @ExceptionHandler(AmqpTimeoutException.class)
    public ResponseEntity<ErrorResponseDTO> handleAmqpTimeoutException(
            AmqpTimeoutException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "AMQP_TIMEOUT_EXCEPTION",
                "RabbitMQ response waiting timeout: "+ex.getMessage(),
                HttpStatus.GATEWAY_TIMEOUT.value()
        );

        return new ResponseEntity<>(err, HttpStatus.GATEWAY_TIMEOUT);
    }

    @ExceptionHandler(MessageConversionException.class)
    public ResponseEntity<ErrorResponseDTO> handleMessageConversionException(
            MessageConversionException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "MESSAGE_CONVERSION_EXCEPTION",
                "Message serialization/deserialization exception: "+ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value()
        );

        return new ResponseEntity<>(err, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(AmqpRejectAndDontRequeueException.class)
    public ResponseEntity<ErrorResponseDTO> handleAmqpRejectAndDontRequeueException(
            AmqpRejectAndDontRequeueException ex
    ){
        ErrorResponseDTO err = new ErrorResponseDTO(
                "AMQP_REJECT_AND_DONT_REQUEUE_REQUEUE_EXCEPTION",
                "Message is rejected and wil not be put back into the queue: "+ex.getMessage(),
                HttpStatus.BAD_GATEWAY.value()
        );

        return new ResponseEntity<>(err, HttpStatus.BAD_GATEWAY);
    }
}

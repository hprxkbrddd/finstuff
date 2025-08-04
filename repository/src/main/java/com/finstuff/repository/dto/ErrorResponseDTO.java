package com.finstuff.repository.dto;

public record ErrorResponseDTO(
        String errorCode,
        String message,
        int status
) {
}

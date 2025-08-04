package com.finstuff.security2.dto;

public record ErrorResponseDTO(
        String errorCode,
        String message,
        int status
) {
}

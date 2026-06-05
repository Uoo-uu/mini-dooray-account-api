package com.nhnacademy.accountapi.dto.response;

public record ErrorResponse(
        int status,
        String code,
        String message
) {
}

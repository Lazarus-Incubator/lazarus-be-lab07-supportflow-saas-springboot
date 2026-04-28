package com.supportflow.common.api;

public record ErrorResponse(
        String code,
        String message
) {
}

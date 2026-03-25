package com.accenture.franchise.infrastructure.exception;

import java.time.Instant;

public record ErrorResponse(
        String message,
        Instant timestamp
) {
}

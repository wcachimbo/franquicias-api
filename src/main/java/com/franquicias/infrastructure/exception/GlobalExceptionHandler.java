package com.franquicias.infrastructure.exception;

import com.franquicias.domain.exception.BusinessConflictException;
import com.franquicias.domain.exception.MessageCode;
import com.franquicias.domain.exception.ResourceNotFoundException;
import java.time.Instant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.support.WebExchangeBindException;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleNotFound(
            ResourceNotFoundException ex, ServerWebExchange exchange) {
        logClientFailure(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), exchange);
    }

    @ExceptionHandler(BusinessConflictException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleConflict(
            BusinessConflictException ex, ServerWebExchange exchange) {
        logClientFailure(HttpStatus.CONFLICT, ex.getMessage(), exchange);
        return build(HttpStatus.CONFLICT, ex.getMessage(), exchange);
    }

    @ExceptionHandler(WebExchangeBindException.class)
    public Mono<ResponseEntity<ErrorResponse>> handleValidation(
            WebExchangeBindException ex, ServerWebExchange exchange) {
        String message = ex.getFieldErrors().stream()
                .findFirst()
                .map(error -> switch (error.getCode()) {
                    case "NotBlank" -> MessageCode.NAME_REQUIRED.format();
                    case "NotNull" -> MessageCode.FIELD_REQUIRED.format(error.getField());
                    case "PositiveOrZero" -> MessageCode.STOCK_MUST_BE_NON_NEGATIVE.format();
                    default -> MessageCode.INVALID_DATA.format();
                })
                .orElse(MessageCode.INVALID_DATA.format());
        logClientFailure(HttpStatus.BAD_REQUEST, message, exchange);
        return build(HttpStatus.BAD_REQUEST, message, exchange);
    }

    @ExceptionHandler({IllegalArgumentException.class, ServerWebInputException.class})
    public Mono<ResponseEntity<ErrorResponse>> handleBadRequest(
            RuntimeException ex, ServerWebExchange exchange) {
        logClientFailure(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange);
        return build(HttpStatus.BAD_REQUEST, ex.getMessage(), exchange);
    }

    @ExceptionHandler(Throwable.class)
    public Mono<ResponseEntity<ErrorResponse>> handleUnexpected(
            Throwable ex, ServerWebExchange exchange) {
        log.error("Unexpected error for request {} {}: {}",
                exchange.getRequest().getMethod(),
                exchange.getRequest().getPath().value(),
                ex.getMessage(),
                ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, MessageCode.UNEXPECTED_ERROR.format(), exchange);
    }

    private void logClientFailure(HttpStatus status, String message, ServerWebExchange exchange) {
        log.warn("Request failed with status {}: {} {} - {}",
                status.value(),
                exchange.getRequest().getMethod(),
                exchange.getRequest().getPath().value(),
                message);
    }

    private Mono<ResponseEntity<ErrorResponse>> build(
            HttpStatus status, String message, ServerWebExchange exchange) {
        String path = exchange.getRequest().getPath().value();
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                message,
                path);
        return Mono.just(ResponseEntity.status(status).body(body));
    }
}

package com.franquicias.domain.exception;

public class BusinessConflictException extends RuntimeException {

    public BusinessConflictException(MessageCode messageCode, Object... arguments) {
        super(messageCode.format(arguments));
    }
}

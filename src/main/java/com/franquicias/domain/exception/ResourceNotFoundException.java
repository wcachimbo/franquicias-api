package com.franquicias.domain.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(MessageCode messageCode, Object... arguments) {
        super(messageCode.format(arguments));
    }
}

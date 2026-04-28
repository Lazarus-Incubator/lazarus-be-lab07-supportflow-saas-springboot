package com.supportflow.common.exception;

public class NotFoundException extends DomainException {

    public NotFoundException(String message) {
        super("RESOURCE_NOT_FOUND", message);
    }
}

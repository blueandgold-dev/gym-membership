package com.example.gymmembership.production;

public class ResourceBusyException extends RuntimeException {

    public ResourceBusyException(String message) {
        super(message);
    }
}

package com.aeropath.exceptions;

public class InsufficientBatteryException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InsufficientBatteryException(String message) {
        super(message);
    }
}
package com.gila.notification.exception;

public class NoSubscribersException extends RuntimeException {
    public NoSubscribersException(String message) {
        super(message);
    }
}

package com.example.demo.exception;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class ServiceException extends RuntimeException {

    private final LocalDateTime timestamp;
    private final String code;

    public ServiceException(String code, String message) {
        super(message);
        this.timestamp = LocalDateTime.now();
        this.code = code;
    }
}

package com.project.sync_service.sync_service.connectors;

public class RateLimitException extends RuntimeException {
    public RateLimitException(String msg) {
        super(msg);
    }
}
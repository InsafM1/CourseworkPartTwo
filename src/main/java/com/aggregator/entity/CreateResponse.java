package com.aggregator.entity;

import java.time.LocalDateTime;

public class CreateResponse<T> {
    private final int status;
    private final T message;
    private final LocalDateTime timestamp;

    public CreateResponse(int status, T message) {
        this.status = status;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public int getStatus() {
        return status;
    }

    public T getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

package com.aggregator.controller.exception;

import com.aggregator.entity.CreateResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ExceptionController {
    private static final Logger log = LoggerFactory.getLogger(ExceptionController.class);

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<CreateResponse<String>>  handleConflict(IllegalStateException e) {
        log.warn("Conflict error: {}", e.getMessage());
        HttpStatus status = HttpStatus.CONFLICT;
        CreateResponse<String> response = new CreateResponse<>(status.value(), e.getMessage());
        return new ResponseEntity<>(response, buildHeaders(), status);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<CreateResponse<String>>  handleBadRequest(IllegalArgumentException e) {
        log.warn("Bad request: {}", e.getMessage());
        HttpStatus status = HttpStatus.BAD_REQUEST;
        CreateResponse<String> response = new CreateResponse<>(status.value(), e.getMessage());
        return new ResponseEntity<>(response, buildHeaders(), status);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<CreateResponse<String>>  handleInternalError(RuntimeException e) {
        log.warn("Internal error: {}", e.getMessage());
        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        CreateResponse<String> response = new CreateResponse<>(status.value(), e.getMessage());
        return new ResponseEntity<>(response, buildHeaders(), status);
    }
}

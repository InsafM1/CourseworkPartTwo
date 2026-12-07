package com.aggregator.controller;

import com.aggregator.config.PollingConfig;
import com.aggregator.entity.CreateResponse;
import com.aggregator.entity.dto.CreatePostRequest;
import com.aggregator.scheduler.PollingScheduler;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/polling")
public class PollingController {
    private final PollingScheduler pollingScheduler;
    private final PollingConfig pollingConfig;

    public PollingController(PollingScheduler pollingScheduler,
                             PollingConfig pollingConfig) {
        this.pollingScheduler = pollingScheduler;
        this.pollingConfig = pollingConfig;
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @PostMapping("/start")
    public ResponseEntity<CreateResponse<String>> start(@RequestBody(required = false) CreatePostRequest request) {
        List<String> sources = (request != null && request.sources() != null) ? request.sources() : List.of();
        Map<String, List<Map<String, String>>> params = (request != null && request.params() != null) ? request.params() : Map.of();
        String format = (request != null) ? request.format() : null;

        pollingScheduler.start(sources, params, format);

        HttpStatus status = HttpStatus.OK;
        CreateResponse<String> response = new CreateResponse<>(status.value(), "polling started successfully");
        return new ResponseEntity<>(response, buildHeaders(), status);
    }

    @PostMapping("/stop")
    public ResponseEntity<CreateResponse<String>> stop() {
        pollingScheduler.stop();

        HttpStatus status = HttpStatus.OK;
        CreateResponse<String> response = new CreateResponse<>(status.value(), "polling stopped successfully");
        return new ResponseEntity<>(response, buildHeaders(), status);
    }

    @GetMapping("/status")
    public ResponseEntity<CreateResponse<Map<String, Object>>> status() {
        HttpStatus status = HttpStatus.OK;
        CreateResponse<Map<String, Object>> response = new CreateResponse<>(status.value(), Map.of(
                "running", pollingScheduler.isRunning(),
                "n", pollingConfig.getN(),
                "t", pollingConfig.getT()
        ));
        return new ResponseEntity<>(response, buildHeaders(), status);
    }
}
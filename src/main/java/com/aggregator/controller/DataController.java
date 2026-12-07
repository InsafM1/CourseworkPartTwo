package com.aggregator.controller;

import com.aggregator.core.model.AggregatedItem;
import com.aggregator.core.storage.Storage;
import com.aggregator.entity.CreateResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/data")
public class DataController {
    private final Map<String, Storage> storages;

    public DataController(@Qualifier("storagesByFormat") Map<String, Storage> storages) {
        this.storages = storages;
    }

    private HttpHeaders buildHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }

    @GetMapping
    public ResponseEntity<CreateResponse<List<AggregatedItem>>> getData(@RequestParam(required = false) String source,
                                                                        @RequestParam(defaultValue = "${app.storage.default-storage.format}") String format) {
        Storage storage = storages.get(format);
        if (storage == null) {
            throw new IllegalArgumentException("Unknown format: " + format);
        }

        List<AggregatedItem> items = (source == null) ? storage.load() : storage.loadBySource(source);
        HttpStatus status = HttpStatus.OK;
        CreateResponse<List<AggregatedItem>> response = new CreateResponse<>(status.value(), items);
        return new ResponseEntity<>(response, buildHeaders(), status);
    }
}
